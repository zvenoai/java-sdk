# Changelog

## Unreleased

- API contract 3.102.0. Tool containers: `client.containers()` creates, lists, reads and deletes containers; `client.containers().files()` lists, uploads, downloads, deletes and promotes container files.
- File download: `files().getContent()`.
- File upload accepts an expiry (`expiresAfterAnchor`, `expiresAfterSeconds`).
- `stop` in Responses requests accepts a string or an array of strings; the model catalogue can be filtered by `embeddings`.
- An error that arrives inside a 200 response of a long non-streaming request is thrown as its usual error class and retried like any other error status. Before, it was a deserialization failure.
- The default timeout is 10 minutes instead of 60 seconds, so long generations are not cut off.
- Every POST carries an `Idempotency-Key`, the same one on retries: a retried `videos().create()` returns the first job instead of paying for a second video.
- `audio().transcribe()`: `timestampGranularitiesArray`, `includeArray`, `knownSpeakerNamesArray` and `knownSpeakerReferencesArray` are lists and take effect. They replace single-string parameters that were sent under names the API does not read.
- `images().generateStream()`: image streaming with typed events: partial images, the finished image and an error.
- Transcription `usage.seconds` accepts fractions of a second.
- `addInterceptor` on the client builder.
- Tools in the Anthropic Messages API: the `signature` of a thinking block is typed, so a dialogue can be continued with it; server tools such as `web_search_20250305` no longer require `input_schema`; requests accept `provider`, `models`, `fallbacks`, `plugins` and a top-level `cache_control`.
- Responses stream events are typed with `item_id`, `text`, `refusal`, `arguments`, `annotation`, `code` and `message`; output items with `encrypted_content`. `truncation` accepts `"auto"` and `"disabled"`.
- Model providers list `routes`: the vendors behind a provider with their prices. The `endpoints` field is gone, the API never filled it. Responses results carry `service_tier`, `reasoning`, `text`, `tool_choice`, `parallel_tool_calls` and `truncation`.
- Requests name the SDK and its version in `User-Agent`; your own value is kept.
- `null` in a required field of a response no longer fails the call after the request has been paid for.
- A stream cut by a network error or a timeout throws `ZvenoAIException`. Before, the iteration just ended and the partial answer looked complete.
- Embeddings requested with `encoding_format: base64` are decoded to numbers; the response used to fail to parse.
- Streaming methods return `Stream`, which is closeable: open it in `try` so that leaving the loop early closes the connection.
- Responses stream events: `response` is always a `ResponsesResponse`. Before, events without text in the response, such as `response.created` and `response.completed` after a tool call, were dropped together with `usage`. `getOutputText()` returns `Optional`: the API omits the field when there is no text. A malformed stream event is reported without its content.
- The error class follows the HTTP status in every method, also when a proxy answers with an HTML page. Before, a wrong key in the credits, key or models methods and an HTML 502 were a bare `ZvenoAIApiException`.

## 0.1.0

- First release. Client generated from the ZvenoAI OpenAPI specification: chat, Responses, Anthropic Messages, embeddings, rerank, images, video, speech recognition, files, moderation, models and providers, generations, key, credits, activity.
- Streaming for chat, Responses and Anthropic Messages (`sendStream`), sync and async clients.
- Chat streaming: a mid-stream error is typed as `chunk.getError()` on the last chunk.
- Typed provider routing (`provider`) and fallback models (`models`).
