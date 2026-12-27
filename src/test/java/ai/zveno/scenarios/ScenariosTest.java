package ai.zveno.scenarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.zveno.ZvenoAI;
import ai.zveno.errors.PaymentRequiredError;
import ai.zveno.resources.chat.requests.SendChatRequest;
import ai.zveno.resources.chat.requests.SendChatStreamRequest;
import ai.zveno.resources.messages.requests.SendMessagesStreamRequest;
import ai.zveno.types.AnthropicMessage;
import ai.zveno.types.AnthropicMessagesStreamEvent;
import ai.zveno.types.ChatCompletionResponse;
import ai.zveno.types.ChatCompletionStreamChunk;
import ai.zveno.types.ChatMessage;
import ai.zveno.types.ChatMessageContent;
import ai.zveno.types.KeyResponse;
import ai.zveno.types.ProviderMaxPrice;
import ai.zveno.types.ProviderPreferences;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Сценарии клиента на локальном мок-сервере: тело запроса, разбор ответа, поток событий, ошибки. */
class ScenariosTest {
  private static final ObjectMapper JSON = new ObjectMapper();
  private static final List<ChatMessage> HI =
      List.of(ChatMessage.builder().role("user").content(ChatMessageContent.of("hi")).build());

  private MockWebServer server;
  private ZvenoAI client;

  @BeforeEach
  void setUp() throws Exception {
    server = new MockWebServer();
    server.start();
    client = ZvenoAI.builder().apiKey("zv-test").url(server.url("/").toString()).maxRetries(0).build();
  }

  @AfterEach
  void tearDown() throws Exception {
    server.shutdown();
  }

  private static MockResponse json(int status, String body) {
    return new MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body);
  }

  private static MockResponse sse(String body) {
    return new MockResponse().setHeader("Content-Type", "text/event-stream").setBody(body);
  }

  private JsonNode lastBody(RecordedRequest request) throws Exception {
    return JSON.readTree(request.getBody().readUtf8());
  }

  @Test
  void chatSendsTypedProviderAndReadsStringContent() throws Exception {
    server.enqueue(json(200, "{\"id\":\"gen-1\",\"object\":\"chat.completion\",\"created\":1,\"model\":\"m/x\","
        + "\"choices\":[{\"index\":0,\"finish_reason\":\"stop\",\"message\":{\"role\":\"assistant\",\"content\":\"ок\"}}]}"));
    ChatCompletionResponse out = client.chat().send(SendChatRequest.builder()
        .model("anthropic/claude-sonnet-4.5")
        .messages(HI)
        .provider(ProviderPreferences.builder().zdr(true).sort("price")
            .maxPrice(ProviderMaxPrice.builder().prompt(0.5).build()).build())
        .models(List.of("openai/gpt-5"))
        .build());

    String text = out.getChoices().get(0).getMessage().getContent().orElseThrow().visit(new ChatMessageContent.Visitor<String>() {
      public String visit(String value) { return value; }
      public String visit(List<ai.zveno.types.MessageContentPart> value) { return "array"; }
    });
    assertEquals("ок", text);

    RecordedRequest request = server.takeRequest();
    assertEquals("/v1/chat/completions", request.getPath());
    assertEquals("Bearer zv-test", request.getHeader("Authorization"));
    JsonNode body = lastBody(request);
    assertEquals("price", body.at("/provider/sort").asText());
    assertTrue(body.at("/provider/zdr").asBoolean());
    assertEquals(0.5, body.at("/provider/max_price/prompt").asDouble());
    assertEquals("openai/gpt-5", body.at("/models/0").asText());
  }

  @Test
  void chatStreamYieldsChunksUntilDone() throws Exception {
    String chunk = "{\"id\":\"g\",\"object\":\"chat.completion.chunk\",\"created\":1,\"model\":\"m/x\","
        + "\"choices\":[{\"index\":0,\"delta\":{\"content\":\"%s\"},\"finish_reason\":null}]}";
    server.enqueue(sse("data: " + String.format(chunk, "при") + "\n\n"
        + "data: " + String.format(chunk, "вет") + "\n\ndata: [DONE]\n\n"));
    StringBuilder text = new StringBuilder();
    for (ChatCompletionStreamChunk c : client.chat().sendStream(
        SendChatStreamRequest.builder().model("m/x").messages(HI).build())) {
      text.append(c.getChoices().get(0).getDelta().getContent().orElse(""));
    }
    assertEquals("привет", text.toString());
    assertTrue(lastBody(server.takeRequest()).get("stream").asBoolean());
  }

  @Test
  void chatStreamExposesMidStreamError() throws Exception {
    server.enqueue(sse("data: {\"id\":\"g\",\"object\":\"chat.completion.chunk\",\"created\":1,"
        + "\"model\":\"m/x\",\"choices\":[{\"index\":0,\"delta\":{\"content\":\"при\"},"
        + "\"finish_reason\":null}]}\n\n"
        + "data: {\"id\":\"g\",\"object\":\"chat.completion.chunk\",\"created\":1,\"model\":\"m/x\","
        + "\"choices\":[{\"index\":0,\"delta\":{},\"finish_reason\":\"error\"}],"
        + "\"error\":{\"code\":502,\"message\":\"upstream failed\"}}\n\ndata: [DONE]\n\n"));
    List<ChatCompletionStreamChunk> got = new ArrayList<>();
    for (ChatCompletionStreamChunk c : client.chat().sendStream(
        SendChatStreamRequest.builder().model("m/x").messages(HI).build())) {
      got.add(c);
    }
    assertEquals(2, got.size());
    assertTrue(!got.get(0).getError().isPresent());
    assertEquals("upstream failed", got.get(1).getError().get().getMessage());
  }

  @Test
  void messagesStreamParsesNamedAnthropicEvents() throws Exception {
    String[] events = {
      "{\"type\":\"message_start\",\"message\":{\"id\":\"msg_1\",\"type\":\"message\",\"role\":\"assistant\","
          + "\"content\":[],\"stop_reason\":null,\"stop_sequence\":null,\"usage\":{\"input_tokens\":5,\"output_tokens\":0}}}",
      "{\"type\":\"content_block_start\",\"index\":0,\"content_block\":{\"type\":\"text\",\"text\":\"\"}}",
      "{\"type\":\"ping\"}",
      "{\"type\":\"content_block_delta\",\"index\":0,\"delta\":{\"type\":\"text_delta\",\"text\":\"при\"}}",
      "{\"type\":\"content_block_delta\",\"index\":0,\"delta\":{\"type\":\"text_delta\",\"text\":\"вет\"}}",
      "{\"type\":\"content_block_stop\",\"index\":0}",
      "{\"type\":\"message_delta\",\"delta\":{\"stop_reason\":\"end_turn\",\"stop_sequence\":null},\"usage\":{\"output_tokens\":2}}",
      "{\"type\":\"message_stop\"}",
    };
    StringBuilder stream = new StringBuilder();
    for (String e : events) {
      stream.append("event: ").append(JSON.readTree(e).get("type").asText()).append("\ndata: ").append(e).append("\n\n");
    }
    server.enqueue(sse(stream.toString()));

    List<AnthropicMessagesStreamEvent> got = new ArrayList<>();
    for (AnthropicMessagesStreamEvent e : client.messages().sendStream(SendMessagesStreamRequest.builder()
        .model("anthropic/claude-sonnet-4.5")
        .maxTokens(64)
        .addMessages(AnthropicMessage.builder().role("user").content("hi").build())
        .build())) {
      got.add(e);
    }

    assertEquals(events.length, got.size());
    assertEquals("message_start", got.get(0).getType());
    assertEquals("msg_1", got.get(0).getMessage().orElseThrow().getId().orElseThrow());
    StringBuilder text = new StringBuilder();
    for (AnthropicMessagesStreamEvent e : got) {
      if (e.getType().equals("content_block_delta")) {
        text.append(e.getDelta().orElseThrow().getText().orElse(""));
      }
    }
    assertEquals("привет", text.toString());
    assertEquals("end_turn", got.get(6).getDelta().orElseThrow().getStopReason().orElseThrow());
    assertTrue(lastBody(server.takeRequest()).get("stream").asBoolean());
  }

  @Test
  void keyIsTyped() throws Exception {
    server.enqueue(json(200, "{\"data\":{\"label\":\"zv-...abcd\",\"usage\":12.5,\"balance\":100.25,"
        + "\"limit\":null,\"limit_remaining\":null,\"is_free_tier\":false,\"currency\":\"RUB\"}}"));
    KeyResponse key = client.key().get();
    assertEquals(100.25, key.getData().getBalance());
    assertEquals("/v1/key", server.takeRequest().getPath());
  }

  @Test
  void paymentRequiredMapsToErrorClass() {
    server.enqueue(json(402, "{\"error\":{\"code\":402,\"message\":\"Insufficient balance\"}}"));
    PaymentRequiredError err = assertThrows(PaymentRequiredError.class,
        () -> client.chat().send(SendChatRequest.builder().model("m/x").messages(HI).build()));
    assertEquals(402, err.statusCode());
  }

  @Test
  void modelProvidersListRoutesWithPrices() throws Exception {
    server.enqueue(new MockResponse().setHeader("Content-Type", "application/json").setBody(
        "{\"model_id\":\"1\",\"model_slug\":\"a/b\",\"model_name\":\"B\",\"providers\":[{\"id\":\"p\",\"provider\":\"x\","
            + "\"provider_model_id\":\"c\",\"updated_at\":\"x\",\"routes\":[{\"provider\":\"DeepInfra\","
            + "\"pricing\":{\"base\":{\"prompt_per_1k\":\"0.3\",\"completion_per_1k\":\"1.5\"}}}]}]}"));
    var route = client.models().listProviders("a", "b").getProviders().get(0).getRoutes().get().get(0);
    assertEquals("DeepInfra", route.getProvider());
    assertEquals("0.3", route.getPricing().getBase().getPromptPer1K());
  }
}
