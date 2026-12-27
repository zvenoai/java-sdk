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

## 0.1.0

- First release. Client generated from the ZvenoAI OpenAPI specification: chat, Responses, Anthropic Messages, embeddings, rerank, images, video, speech recognition, files, moderation, models and providers, generations, key, credits, activity.
- Streaming for chat, Responses and Anthropic Messages (`sendStream`), sync and async clients.
- Chat streaming: a mid-stream error is typed as `chunk.getError()` on the last chunk.
- Typed provider routing (`provider`) and fallback models (`models`).
