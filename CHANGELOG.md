# Changelog

## 0.1.0

- First release. Client generated from the ZvenoAI OpenAPI specification: chat, Responses, Anthropic Messages, embeddings, rerank, images, video, speech recognition, files, moderation, models and providers, generations, key, credits, activity.
- Streaming for chat, Responses and Anthropic Messages (`sendStream`), sync and async clients.
- Chat streaming: a mid-stream error is typed as `chunk.getError()` on the last chunk.
- Typed provider routing (`provider`) and fallback models (`models`).
