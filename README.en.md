# ZvenoAI SDK for Java

[Русский](https://github.com/zvenoai/java-sdk/blob/main/README.md) · [Method reference](https://github.com/zvenoai/java-sdk/blob/main/REFERENCE.md)

The official SDK for [ZvenoAI](https://zveno.ai): hundreds of models (Claude, GPT, Gemini, DeepSeek, Qwen and more) behind one API key, billed in rubles. A typed client for every public API method: chat, Responses, Anthropic Messages, embeddings, images, video, speech recognition, files, moderation, the model catalogue with ruble prices, balance, key spend and the cost of each generation.

The SDK is generated from the ZvenoAI OpenAPI specification, so request and response types match the API.

## Install

Maven:

```xml
<dependency>
  <groupId>ai.zveno</groupId>
  <artifactId>zvenoai</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle:

```kotlin
implementation("ai.zveno:zvenoai:0.1.0")
```

Requires Java 11+. Create a key in the [dashboard](https://zveno.ai/api-keys):

```bash
export ZVENOAI_API_KEY="sk-..."
```

## Quick start

```java
import ai.zveno.ZvenoAI;
import ai.zveno.resources.chat.requests.SendChatRequest;
import ai.zveno.types.ChatMessage;
import ai.zveno.types.ChatMessageContent;
import java.util.List;

ZvenoAI client = ZvenoAI.builder().build(); // key from ZVENOAI_API_KEY or .apiKey("sk-...")

var completion = client.chat().send(SendChatRequest.builder()
    .model("anthropic/claude-sonnet-4.6")
    .messages(List.of(ChatMessage.builder()
        .role("user")
        .content(ChatMessageContent.of("Hi! Tell me about yourself in two sentences."))
        .build()))
    .build());
System.out.println(completion.getChoices().get(0).getMessage().getContent());
```

Models are always named `vendor/model`. List them with `client.models().list()` or in the [catalogue](https://zveno.ai/models).

### Streaming

```java
try (var stream = client.chat().sendStream(SendChatStreamRequest.builder()
    .model("deepseek/deepseek-v4.1-flash")
    .messages(messages)
    .build())) {
  for (var chunk : stream) {
    chunk.getError().ifPresent(e -> { throw new RuntimeException("stream failed: " + e.getMessage()); });
    if (!chunk.getChoices().isEmpty()) {
      System.out.print(chunk.getChoices().get(0).getDelta().getContent().orElse(""));
    }
  }
}
```

Leaving the loop early does not close the connection, so open the stream in `try`: leaving the block closes it.

If an error happens mid-stream, the HTTP status is already 200: it arrives as the last chunk with `finish_reason: "error"` and `chunk.getError()`. Check it, or a cut-off answer looks like a success.

`client.responses().sendStream()` and `client.messages().sendStream()` (Anthropic Messages) work the same way. The async client is `AsyncZvenoAI`; its methods return `CompletableFuture`.

## Provider routing

```java
client.chat().send(SendChatRequest.builder()
    .model("anthropic/claude-sonnet-4.6")
    .messages(messages)
    .provider(ProviderPreferences.builder()
        .zdr(true)        // zero data retention providers only
        .sort("price")    // cheapest first
        .build())
    .models(List.of("openai/gpt-5")) // fallback model
    .build());
```

A constraint that cannot be met rejects the request with a 400 instead of silently picking something else.

## Cost, balance and spend

```java
var key = client.key().get().getData();
System.out.println(key.getBalance()); // rubles
```

The cost of a single generation: `client.generations().get(...)` with the response `id`.

## Other methods

| Method | What it does |
|---|---|
| `client.responses().send()` | Responses API |
| `client.messages().send()`, `sendStream()` | Anthropic Messages API, single response or event stream |
| `client.embeddings().generate()` | Embeddings |
| `client.rerank().rerank()` | Rerank documents against a query. Not available yet: the API answers 501 |
| `client.images().generate()`, `generateStream()` | Image generation, a plain response or a stream with partial images |
| `client.videos().create()`, `get()`, `getContent()` | Video generation |
| `client.audio().transcribe()` | Speech recognition |
| `client.files().upload()`, `list()`, `get()`, `getContent()`, `delete()` | Files |
| `client.containers().create()`, `list()`, `get()`, `delete()`, `client.containers().files()` | Tool containers: lifecycle, files, promoting a result to the Files API |
| `client.moderations().create()` | Moderation |

## Errors

A 4xx or 5xx response throws its own exception class from `ai.zveno.errors`: `BadRequestError`, `UnauthorizedError`, `PaymentRequiredError` (not enough money on the balance or in the key limit), `TooManyRequestsError` and others. Each has `statusCode()` and `body()`.

## Configuration

`ZvenoAI.builder()` takes `.timeout(seconds)` (600 by default), `.maxRetries(n)`, `.url(...)` for a custom base URL and `.httpClient(...)` for your own `OkHttpClient`. Every method accepts `RequestOptions`. Raw responses with headers: `client.chat().withRawResponse()`.

A retried video is not paid for twice: the SDK sends `videos().create()` with an `Idempotency-Key` header, and the retry returns the first job. You can pass your own key in the request.

## Known limitations

- `rerank` is not available yet: the API answers 501. The method stays in the SDK and will work without an upgrade once it is enabled.
- `audio().transcribe()` parses JSON responses only: use `response_format` `json` or `verbose_json`.

## Versioning

The SDK follows [semver](https://semver.org/). While on `0.x`, a minor release may change the public surface; changes are listed in the [CHANGELOG](https://github.com/zvenoai/java-sdk/blob/main/CHANGELOG.md).

## Docs and support

- API docs: https://zveno.ai/docs
- Models and prices: https://zveno.ai/models
- Support: support@zveno.ai

## License

Apache-2.0
