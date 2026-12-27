package ai.zveno.scenarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.zveno.ZvenoAI;
import ai.zveno.resources.messages.requests.SendMessagesRequest;
import ai.zveno.resources.responses.requests.SendResponsesStreamRequest;
import ai.zveno.resources.responses.types.SendResponsesStreamRequestTruncation;
import ai.zveno.types.AnthropicFallback;
import ai.zveno.types.AnthropicMessage;
import ai.zveno.types.AnthropicMessagesResponse;
import ai.zveno.types.AnthropicTool;
import ai.zveno.types.AnthropicToolInputSchema;
import ai.zveno.types.ResponsesStreamEvent;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Диалог с инструментами в Messages и Responses. */
class ToolsTest {
  private MockWebServer server;
  private ZvenoAI client;

  @BeforeEach
  void setUp() throws Exception {
    server = new MockWebServer();
    server.start();
    client = ZvenoAI.builder().apiKey("k").url(server.url("/").toString()).maxRetries(0).build();
  }

  @AfterEach
  void tearDown() throws Exception {
    server.shutdown();
  }

  private static SendMessagesRequest request(List<AnthropicMessage> messages) {
    return SendMessagesRequest.builder()
        .model("anthropic/claude-sonnet-4.6")
        .maxTokens(2048)
        .messages(messages)
        .tools(List.of(
            AnthropicTool.builder().name("weather")
                .inputSchema(AnthropicToolInputSchema.builder().type("object").build()).build(),
            AnthropicTool.builder().name("web_search").type("web_search_20250305").maxUses(2).build()))
        .fallbacks(List.of(AnthropicFallback.builder().model("anthropic/claude-haiku-4.5").build()))
        .build();
  }

  @Test
  void messagesReturnSignedThinkingAndAcceptServerTool() throws Exception {
    String content = "[{\"type\":\"thinking\",\"thinking\":\"нужна погода\",\"signature\":\"c2ln\"}]";
    MockResponse answer = new MockResponse().setHeader("Content-Type", "application/json").setBody(
        "{\"id\":\"m\",\"type\":\"message\",\"role\":\"assistant\",\"content\":" + content
            + ",\"model\":\"x\",\"stop_reason\":\"tool_use\",\"stop_sequence\":null,"
            + "\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}");
    server.enqueue(answer);
    server.enqueue(answer.clone());
    AnthropicMessage question = AnthropicMessage.builder().role("user").content("Погода?").build();
    AnthropicMessagesResponse first = client.messages().send(request(List.of(question)));
    assertEquals("c2ln", first.getContent().get(0).getSignature().get());
    server.takeRequest();

    client.messages().send(request(List.of(question,
        AnthropicMessage.builder().role("assistant").content(first.getContent()).build())));
    String sent = server.takeRequest().getBody().readUtf8();
    assertTrue(sent.contains("\"signature\":\"c2ln\""), sent);
    assertTrue(sent.contains("\"max_uses\":2"), sent);
    assertTrue(sent.contains("\"fallbacks\":[{\"model\":\"anthropic/claude-haiku-4.5\"}]"), sent);
    assertEquals(1, sent.split("input_schema", -1).length - 1, sent);
  }

  @Test
  void responsesEventsCarryItemIdAndEncryptedReasoning() throws Exception {
    server.enqueue(new MockResponse().setHeader("Content-Type", "text/event-stream").setBody(
        "data: {\"type\":\"response.output_item.done\",\"item\":{\"type\":\"reasoning\",\"encrypted_content\":\"ZW5j\"}}\n\n"
            + "data: {\"type\":\"response.function_call_arguments.done\",\"item_id\":\"fc_1\",\"arguments\":\"{}\"}\n\n"
            + "data: {\"type\":\"error\",\"code\":\"server_error\",\"message\":\"сбой\"}\n\n"));
    List<ResponsesStreamEvent> events = new ArrayList<>();
    client.responses().sendStream(SendResponsesStreamRequest.builder()
        .model("openai/gpt-5.5")
        .input("Погода?")
        .truncation(SendResponsesStreamRequestTruncation.of("auto"))
        .build()).forEach(events::add);

    assertEquals("ZW5j", events.get(0).getItem().get().getEncryptedContent().get());
    assertEquals("fc_1", events.get(1).getItemId().get());
    assertEquals("{}", events.get(1).getArguments().get());
    assertEquals("сбой", events.get(2).getMessage().get());
    assertTrue(server.takeRequest().getBody().readUtf8().contains("\"truncation\":\"auto\""));
  }

  @Test
  void responsesStreamKeepsEventsWithoutTextAndTheirUsage() throws Exception {
    String response = "\"id\":\"resp_1\",\"object\":\"response\",\"created_at\":1,\"model\":\"m/x\",\"output\":[]";
    server.enqueue(new MockResponse().setHeader("Content-Type", "text/event-stream").setBody(
        "data: {\"type\":\"response.created\",\"response\":{" + response + ",\"status\":\"in_progress\"}}\n\n"
            + "data: {\"type\":\"response.completed\",\"response\":{" + response + ",\"status\":\"completed\","
            + "\"usage\":{\"input_tokens\":3,\"output_tokens\":1,\"total_tokens\":4}}}\n\n"
            + "data: {\"type\":\"response.failed\",\"response\":{\"id\":\"resp_1\",\"status\":\"failed\","
            + "\"error\":{\"code\":\"server_error\",\"message\":\"сбой\"}}}\n\n"));
    List<ResponsesStreamEvent> events = new ArrayList<>();
    client.responses().sendStream(SendResponsesStreamRequest.builder().model("m/x").build()).forEach(events::add);

    assertEquals(3, events.size());
    assertEquals("in_progress", events.get(0).getResponse().get().getStatus());
    assertEquals(4, events.get(1).getResponse().get().getUsage().get().getTotalTokens());
    assertEquals("сбой", events.get(2).getResponse().get().getError().get().getMessage());
  }

  @Test
  void malformedStreamEventStaysOutOfTheLog() throws Exception {
    server.enqueue(new MockResponse().setHeader("Content-Type", "text/event-stream").setBody(
        "data: {\"type\":\"response.output_text.delta\",\"output_index\":\"секретный ответ\"}\n\n"
            + "data: {\"type\":\"response.output_text.delta\",\"delta\":\"да\"}\n\n"));
    List<ResponsesStreamEvent> events = new ArrayList<>();
    ByteArrayOutputStream log = new ByteArrayOutputStream();
    PrintStream original = System.err;
    System.setErr(new PrintStream(log, true, StandardCharsets.UTF_8));
    try {
      client.responses().sendStream(SendResponsesStreamRequest.builder().model("m/x").build()).forEach(events::add);
    } finally {
      System.setErr(original);
    }

    assertEquals(1, events.size());
    String printed = log.toString(StandardCharsets.UTF_8);
    assertTrue(printed.contains("Failed to parse SSE event"), printed);
    assertFalse(printed.contains("секретный ответ"), printed);
  }
}
