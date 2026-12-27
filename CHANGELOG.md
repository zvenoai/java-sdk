# Changelog

## Unreleased

- API contract 3.102.0. Tool containers: `client.containers()` creates, lists, reads and deletes containers; `client.containers().files()` lists, uploads, downloads, deletes and promotes container files.
- File download: `files().getContent()`.
- File upload accepts an expiry (`expiresAfterAnchor`, `expiresAfterSeconds`).
- `stop` in Responses requests accepts a string or an array of strings; the model catalogue can be filtered by `embeddings`.

## 0.1.0

- First release. Client generated from the ZvenoAI OpenAPI specification: chat, Responses, Anthropic Messages, embeddings, rerank, images, video, speech recognition, files, moderation, models and providers, generations, key, credits, activity.
- Streaming for chat, Responses and Anthropic Messages (`sendStream`), sync and async clients.
- Chat streaming: a mid-stream error is typed as `chunk.getError()` on the last chunk.
- Typed provider routing (`provider`) and fallback models (`models`).
