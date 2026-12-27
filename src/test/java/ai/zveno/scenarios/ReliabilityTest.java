package ai.zveno.scenarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeout;

import ai.zveno.AsyncZvenoAI;
import ai.zveno.ZvenoAI;
import ai.zveno.core.ClientOptions;
import ai.zveno.core.Environment;
import ai.zveno.core.RequestOptions;
import ai.zveno.core.ZvenoAIApiException;
import ai.zveno.core.ZvenoAIException;
import ai.zveno.errors.BadGatewayError;
import ai.zveno.errors.ForbiddenError;
import ai.zveno.errors.PaymentRequiredError;
import ai.zveno.errors.UnauthorizedError;
import ai.zveno.resources.chat.requests.SendChatRequest;
import ai.zveno.resources.chat.requests.SendChatStreamRequest;
import ai.zveno.resources.embeddings.requests.EmbeddingsRequest;
import ai.zveno.resources.messages.requests.SendMessagesRequest;
import ai.zveno.resources.responses.requests.SendResponsesRequest;
import ai.zveno.resources.videos.requests.CreateVideoRequest;
import ai.zveno.types.AnthropicMessage;
import ai.zveno.types.ChatCompletionStreamChunk;
import ai.zveno.types.ChatMessage;
import ai.zveno.types.ChatMessageContent;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.SocketPolicy;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Потоки, ошибки долгих запросов и повторы. */
class ReliabilityTest {
  private static final List<ChatMessage> HI =
      List.of(ChatMessage.builder().role("user").content(ChatMessageContent.of("hi")).build());
  private static final SendChatRequest CHAT = SendChatRequest.builder().model("m/x").messages(HI).build();
  private static final String COMPLETION = "{\"id\":\"gen-1\",\"object\":\"chat.completion\",\"created\":1,"
      + "\"model\":\"m/x\",\"choices\":[]}";
  private static final String JOB = "{\"id\":\"job_1\",\"status\":\"pending\",\"polling_url\":\"x\"}";

  private static final String CHUNK = "{\"id\":\"gen-1\",\"object\":\"chat.completion.chunk\",\"created\":1,"
      + "\"model\":\"m/x\",\"choices\":[]}";

  private MockWebServer server;

  @BeforeEach
  void setUp() throws Exception {
    server = new MockWebServer();
    server.start();
  }

  @AfterEach
  void tearDown() throws Exception {
    server.shutdown();
  }

  private ZvenoAI connect(int maxRetries) {
    return ZvenoAI.builder().apiKey("k").url(server.url("/").toString())
        .maxRetries(maxRetries).initialRetryDelayMillis(1L).build();
  }

  private static MockResponse json(int status, String body) {
    return new MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body);
  }

  /** Отказ долгого запроса: HTTP 200, пробелы удержания соединения и тело ошибки. */
  private static MockResponse held(String body) {
    return json(200, "\n         \n\n         \n" + body);
  }

  private List<String> streamed(String... parts) throws Exception {
    StringBuilder body = new StringBuilder();
    for (String part : parts) {
      body.append("data: {\"id\":\"g\",\"object\":\"chat.completion.chunk\",\"created\":1,\"model\":\"m/x\","
          + "\"choices\":[{\"index\":0,\"delta\":{\"content\":\"").append(part)
          .append("\"},\"finish_reason\":null}]}\n\n");
    }
    server.enqueue(new MockResponse().setHeader("Content-Type", "text/event-stream")
        .setBody(body.append("data: [DONE]\n\n").toString()));
    List<String> got = new ArrayList<>();
    for (ChatCompletionStreamChunk c : connect(0).chat().sendStream(
        SendChatStreamRequest.builder().model("m/x").messages(HI).build())) {
      got.add(c.getChoices().get(0).getDelta().getContent().orElse(""));
    }
    return got;
  }

  @Test
  void streamKeepsGoingAfterDoneInText() throws Exception {
    List<String> parts = List.of("Поток заканчивается строкой ", "data: [DONE]", ", после неё событий нет.");
    assertEquals(parts, streamed(parts.toArray(new String[0])));
  }

  @Test
  void streamDeliversEventOfSeveralMegabytes() throws Exception {
    String image = "A".repeat(3 * 1024 * 1024);
    assertEquals(List.of(image), streamed(image));
  }

  @Test
  void errorInside200RaisesByCode() {
    server.enqueue(held("{\"error\":{\"code\":502,\"message\":\"upstream failed\"}}"));
    BadGatewayError err = assertThrows(BadGatewayError.class, () -> connect(0).chat().send(CHAT));
    assertEquals(502, err.statusCode());
  }

  @Test
  void asyncErrorInside200RaisesByCode() {
    server.enqueue(held("{\"error\":{\"code\":502,\"message\":\"upstream failed\"}}"));
    AsyncZvenoAI client = AsyncZvenoAI.builder().apiKey("k").url(server.url("/").toString()).maxRetries(0).build();
    ExecutionException err = assertThrows(ExecutionException.class, () -> client.chat().send(CHAT).get());
    assertInstanceOf(BadGatewayError.class, err.getCause());
  }

  @Test
  void anthropicErrorInside200RaisesByType() {
    server.enqueue(held("{\"error\":{\"type\":\"permission_error\",\"message\":\"no\"},\"type\":\"error\"}"));
    assertThrows(ForbiddenError.class, () -> connect(0).messages().send(SendMessagesRequest.builder()
        .model("m/x").maxTokens(8).addMessages(AnthropicMessage.builder().role("user").content("hi").build()).build()));
  }

  @Test
  void errorInside200IsRetried() {
    server.enqueue(held("{\"error\":{\"code\":503,\"message\":\"busy\"}}"));
    server.enqueue(held(COMPLETION));
    assertEquals("gen-1", connect(1).chat().send(CHAT).getId());
    assertEquals(2, server.getRequestCount());
  }

  @Test
  void failedResponsesResultStaysResult() {
    server.enqueue(held("{\"error\":{\"code\":\"server_error\",\"message\":\"failed\"},\"id\":\"resp_1\","
        + "\"object\":\"response\",\"created_at\":1,\"model\":\"m/x\",\"output\":[],\"status\":\"failed\"}"));
    assertEquals("resp_1", connect(0).responses().send(
        SendResponsesRequest.builder().model("m/x").input("hi").build()).getId());
  }

  @Test
  void videoRetryReusesIdempotencyKey() throws Exception {
    server.enqueue(json(503, "{\"error\":{\"code\":503,\"message\":\"busy\"}}"));
    server.enqueue(json(202, JOB));
    server.enqueue(json(202, JOB));
    server.enqueue(json(202, JOB));
    ZvenoAI client = connect(1);
    CreateVideoRequest request = CreateVideoRequest.builder().model("m/x").prompt("cat").build();
    client.videos().create(request);
    client.videos().create(request);
    client.videos().create(CreateVideoRequest.builder().model("m/x").prompt("cat").idempotencyKey("order-1").build());

    String first = server.takeRequest().getHeader("Idempotency-Key");
    assertNotNull(first);
    assertEquals(first, server.takeRequest().getHeader("Idempotency-Key"));
    assertNotEquals(first, server.takeRequest().getHeader("Idempotency-Key"));
    assertEquals(List.of("order-1"), server.takeRequest().getHeaders().values("Idempotency-Key"));
  }

  @Test
  void idempotencyKeyFromHeadersIsSentOnce() throws Exception {
    server.enqueue(json(202, JOB));
    connect(0).videos().create(CreateVideoRequest.builder().model("m/x").prompt("cat").build(),
        RequestOptions.builder().addHeader("idempotency-key", "order-2").build());
    assertEquals(List.of("order-2"), server.takeRequest().getHeaders().values("Idempotency-Key"));
  }

  @Test
  void defaultTimeoutFitsLongGenerations() {
    assertEquals(600, ClientOptions.builder().environment(Environment.PRODUCTION).build().timeout(null));
  }

  @Test
  void requestTimeoutOverridesDefault() {
    server.enqueue(json(200, COMPLETION).setHeadersDelay(5, TimeUnit.SECONDS));
    assertTimeout(Duration.ofSeconds(4), () -> assertThrows(ZvenoAIException.class,
        () -> connect(0).chat().send(CHAT, RequestOptions.builder().timeout(1).build())));
  }

  @Test
  void userAgentNamesTheSdkUnlessTheCallerSetsItsOwn() throws Exception {
    for (int i = 0; i < 3; i++) {
      server.enqueue(json(200, COMPLETION));
    }
    connect(0).chat().send(CHAT);
    connect(0).chat().send(CHAT, RequestOptions.builder().addHeader("user-agent", "my-app/1").build());
    ZvenoAI.builder().apiKey("k").url(server.url("/").toString()).addHeader("user-agent", "my-app/1").build()
        .chat().send(CHAT);
    assertEquals("zvenoai-java", server.takeRequest().getHeader("User-Agent").split("/")[0]);
    assertEquals(List.of("my-app/1"), server.takeRequest().getHeaders().values("User-Agent"));
    assertEquals(List.of("my-app/1"), server.takeRequest().getHeaders().values("User-Agent"));
  }

  @Test
  void paidAnswerSurvivesNullInRequiredFields() throws Exception {
    server.enqueue(json(200, "{\"id\":\"gen-1\",\"object\":null,\"created\":null,\"model\":\"m/x\",\"choices\":[{\"index\":0,"
        + "\"finish_reason\":null,\"message\":{\"role\":\"assistant\",\"content\":\"ответ\",\"name\":null}}],\"usage\":null}"));
    server.enqueue(json(200, "{\"id\":\"resp_1\",\"status\":\"completed\",\"model\":\"m/x\",\"output\":null,\"output_text\":null}"));
    ZvenoAI client = connect(0);
    assertEquals("ответ", client.chat().send(CHAT).getChoices().get(0).getMessage().getContent().get().get());
    assertEquals(List.of(), client.responses()
        .send(SendResponsesRequest.builder().model("m/x").input("hi").build()).getOutput());
  }

  @Test
  void streamCutInTheMiddleRaisesInsteadOfLookingFinished() {
    server.enqueue(new MockResponse().setHeader("Content-Type", "text/event-stream")
        .setBody("data: " + CHUNK + "\n\n" + "data: " + CHUNK + "\n\n")
        .setSocketPolicy(SocketPolicy.DISCONNECT_DURING_RESPONSE_BODY));
    List<ChatCompletionStreamChunk> chunks = new ArrayList<>();
    assertThrows(ZvenoAIException.class, () -> connect(0).chat()
        .sendStream(SendChatStreamRequest.builder().model("m/x").messages(HI).build()).forEach(chunks::add));
    assertEquals(1, chunks.size());
  }

  @Test
  void base64EmbeddingIsDecodedToNumbers() throws Exception {
    server.enqueue(json(200, "{\"object\":\"list\",\"model\":\"m/x\",\"data\":[{\"object\":\"embedding\",\"index\":0,"
        + "\"embedding\":\"AACAPwAAAL8=\"},{\"object\":\"embedding\",\"index\":1,\"embedding\":[0.25]}]}"));
    var data = connect(0).embeddings()
        .generate(EmbeddingsRequest.builder().model("m/x").input("hi").encodingFormat("base64").build()).getData();
    assertEquals(List.of(1.0, -0.5), data.get(0).getEmbedding());
    assertEquals(List.of(0.25), data.get(1).getEmbedding());
  }

  @Test
  void leavingTheStreamEarlyClosesTheConnection() throws Exception {
    server.enqueue(new MockResponse().setHeader("Content-Type", "text/event-stream")
        .setBody(("data: " + CHUNK + "\n\n").repeat(1000)).throttleBody(500, 50, TimeUnit.MILLISECONDS));
    var stream = connect(0).chat().sendStream(SendChatStreamRequest.builder().model("m/x").messages(HI).build());
    try (stream) {
      stream.iterator().next();
    }
    assertEquals(false, stream.iterator().hasNext());
  }

  @Test
  void errorClassFollowsStatusInEveryMethod() {
    server.enqueue(json(401, "{\"error\":{\"code\":401,\"message\":\"bad key\"}}"));
    server.enqueue(json(402, "{\"error\":{\"code\":402,\"message\":\"no money\"}}"));
    server.enqueue(new MockResponse().setResponseCode(502).setBody("<html>Bad Gateway</html>"));
    server.enqueue(json(418, "{\"error\":{\"code\":418,\"message\":\"teapot\"}}"));
    server.enqueue(json(401, "{\"error\":{\"code\":401,\"message\":\"bad key\"}}"));
    ZvenoAI client = connect(0);
    assertThrows(UnauthorizedError.class, () -> client.credits().get());
    assertThrows(PaymentRequiredError.class, () -> client.credits().get());
    assertThrows(BadGatewayError.class, () -> client.credits().get());
    assertEquals(ZvenoAIApiException.class,
        assertThrows(ZvenoAIApiException.class, () -> client.credits().get()).getClass());
    AsyncZvenoAI async = AsyncZvenoAI.builder().apiKey("k").url(server.url("/").toString()).maxRetries(0).build();
    assertInstanceOf(UnauthorizedError.class,
        assertThrows(ExecutionException.class, () -> async.credits().get().get()).getCause());
  }
}
