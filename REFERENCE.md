# Reference
## Activity
<details><summary><code>client.activity.get() -> V1ActivityResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает активность пользователя, сгруппированную по дате и модели,
за последние 30 завершённых UTC-дней.

Поддерживает фильтрацию по конкретной дате.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.activity().get(
    GetActivityRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**date:** `Optional<String>` — Фильтр по дате (YYYY-MM-DD). Если не указан — последние 30 дней.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Audio
<details><summary><code>client.audio.transcribe(request) -> AudioTranscriptionResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Транскрибирует аудиофайл в текст.
Совместим с OpenAI Audio Transcriptions API — можно использовать любой OpenAI SDK,
указав `base_url: "https://api.zveno.ai/v1"`.

Ограничение на размер файла: **25 MB**.

Поддерживаемые форматы входного аудио: `mp3`, `mp4`, `mpeg`, `mpga`, `m4a`, `wav`, `webm`.

Формат ответа (`response_format`) зависит от модели и подключения.
При прямом подключении:
- `openai/whisper-1` — `json`, `text`, `srt`, `verbose_json`, `vtt`
- `openai/gpt-4o-transcribe`, `openai/gpt-4o-mini-transcribe` — `json`, `text`
- `openai/gpt-4o-transcribe-diarize` — `json`, `text`, `diarized_json` (с сегментами по говорящим)

Для остальных подключений доступны только `json` и `text`. Неподдерживаемый формат возвращает 400 с `error.metadata.reason = response_format_unsupported` до обращения к поставщику.

Референсные аудио-сэмплы говорящих (`known_speaker_references`) передаются как data URLs
и принимают те же форматы, что и входной файл.

Модель указывается в формате `vendor/model` (например, `openai/whisper-1`).

Аутентификация: `Authorization: Bearer <api-key>`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.audio().transcribe(
    new File("path/to/file"),
    RoutesAudioTranscriptionMultipart
        .builder()
        .model("model")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Chat
<details><summary><code>client.chat.sendStream(request) -> Iterable&amp;lt;ChatCompletionStreamChunk&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Создает chat completion запрос к LLM-модели.
Совместим с OpenAI Chat Completions API — можно использовать любой OpenAI SDK,
указав `base_url: "https://api.zveno.ai/v1"`.

Поддерживает:
- Обычный и streaming (`stream: true`) режимы
- Function calling / tool use
- Vision (изображения в сообщениях)
- Structured output (JSON schema, grammar)
- Reasoning (extended thinking)
- Мульти-модельный fallback (`models: [...]`)
- Настройки выбора провайдера (`provider`)

Модель указывается в формате `vendor/model` (например, `openai/gpt-4o`, `anthropic/claude-sonnet-4-20250514`).

Аутентификация: `Authorization: Bearer <api-key>`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.chat().sendStream(
    SendChatStreamRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**audio:** `Optional<AudioConfig>` — Настройки аудиовывода при modalities, включающем "audio"; маршрутизатор требует stream: true
    
</dd>
</dl>

<dl>
<dd>

**frequencyPenalty:** `Optional<Double>` — Штраф за частоту токенов (-2.0 до 2.0)
    
</dd>
</dl>

<dl>
<dd>

**imageConfig:** `Optional<ImageConfig>` — Настройки генерации изображений
    
</dd>
</dl>

<dl>
<dd>

**includeReasoning:** `Optional<Boolean>` — Legacy параметр для включения reasoning в ответ
    
</dd>
</dl>

<dl>
<dd>

**logitBias:** `Optional<Map<String, Double>>` — Смещение для определенных токенов
    
</dd>
</dl>

<dl>
<dd>

**logprobs:** `Optional<Boolean>` — Включить логарифмические вероятности
    
</dd>
</dl>

<dl>
<dd>

**maxCompletionTokens:** `Optional<Integer>` — Максимальное количество токенов для completion
    
</dd>
</dl>

<dl>
<dd>

**maxTokens:** `Optional<Integer>` — Максимальное количество токенов для генерации
    
</dd>
</dl>

<dl>
<dd>

**messages:** `Optional<List<ChatMessage>>` — Список сообщений в чате
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, String>>` — Метаданные для прикрепления к запросу
    
</dd>
</dl>

<dl>
<dd>

**modalities:** `Optional<List<String>>` — Модальности вывода ("text", "image", "audio"); для аудиовывода требуется stream: true
    
</dd>
</dl>

<dl>
<dd>

**n:** `Optional<Integer>` — Количество вариантов/изображений для генерации
    
</dd>
</dl>

<dl>
<dd>

**inputReferences:** `Optional<List<Map<String, Object>>>` — Reference images for image-to-image generation. Preserved as a bag compatible with the router.
    
</dd>
</dl>

<dl>
<dd>

**model:** `Optional<String>` — ID модели для использования. Суффиксы :floor/:nitro задают provider.sort «price»/«throughput»; явный provider.sort в теле запроса имеет приоритет.
    
</dd>
</dl>

<dl>
<dd>

**models:** `Optional<List<String>>` — Список моделей для fallback (в порядке приоритета)
    
</dd>
</dl>

<dl>
<dd>

**presencePenalty:** `Optional<Double>` — Штраф за присутствие токенов (-2.0 до 2.0)
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Настройки выбора провайдера
    
</dd>
</dl>

<dl>
<dd>

**reasoning:** `Optional<ReasoningConfig>` — Настройки reasoning режима
    
</dd>
</dl>

<dl>
<dd>

**reasoningEffort:** `Optional<SendChatStreamRequestReasoningEffort>` — Уровень reasoning в формате OpenAI; альтернатива reasoning.effort. Маршрутизатор нормализует оба параметра.
    
</dd>
</dl>

<dl>
<dd>

**responseFormat:** `Optional<ResponseFormat>` — Формат ответа (JSON schema, grammar)
    
</dd>
</dl>

<dl>
<dd>

**seed:** `Optional<Integer>` — Seed для детерминированной генерации
    
</dd>
</dl>

<dl>
<dd>

**stop:** `Optional<List<String>>` — Последовательности остановки генерации
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — Включить streaming режим; маршрутизатор поддерживает аудиовывод только при stream: true
    
</dd>
</dl>

<dl>
<dd>

**streamOptions:** `Optional<StreamOptions>` — Опции для streaming режима
    
</dd>
</dl>

<dl>
<dd>

**debug:** `Optional<ChatDebugOptions>` — Router debug options. Only honored for Chat Completions with stream=true.
    
</dd>
</dl>

<dl>
<dd>

**temperature:** `Optional<Double>` — Температура сэмплирования (0-2)
    
</dd>
</dl>

<dl>
<dd>

**toolChoice:** `Optional<Object>` — Настройки выбора инструментов
    
</dd>
</dl>

<dl>
<dd>

**tools:** `Optional<List<ChatTool>>` — Список доступных инструментов (функций)
    
</dd>
</dl>

<dl>
<dd>

**topLogprobs:** `Optional<Integer>` — Количество топ вероятностей (0-5)
    
</dd>
</dl>

<dl>
<dd>

**topP:** `Optional<Double>` — Nucleus sampling параметр (0-1)
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<String>` — Уникальный идентификатор пользователя
    
</dd>
</dl>

<dl>
<dd>

**verbosity:** `Optional<String>` — Уровень детализации ответа (low/medium/high/max)
    
</dd>
</dl>

<dl>
<dd>

**plugins:** `Optional<Object>` — Плагины (например, web search: [{"id": "web"}])
    
</dd>
</dl>

<dl>
<dd>

**sessionId:** `Optional<String>` — Сквозной идентификатор сессии клиента (пробрасывается в маршрутизатор без преобразования)
    
</dd>
</dl>

<dl>
<dd>

**cacheControl:** `Optional<AnthropicCacheControl>` 

Автоматический кэш промпта (Claude): поставщик ставит точку кэша на последний кэшируемый блок
и сдвигает её по мере роста диалога. Можно сочетать с точками в частях сообщений,
всего не больше четырёх. У ключа с prompt_cache_enabled ставится сервером,
если в запросе нет ни одной пометки кэша.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.chat.send(request) -> ChatCompletionResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Создает chat completion запрос к LLM-модели.
Совместим с OpenAI Chat Completions API — можно использовать любой OpenAI SDK,
указав `base_url: "https://api.zveno.ai/v1"`.

Поддерживает:
- Обычный и streaming (`stream: true`) режимы
- Function calling / tool use
- Vision (изображения в сообщениях)
- Structured output (JSON schema, grammar)
- Reasoning (extended thinking)
- Мульти-модельный fallback (`models: [...]`)
- Настройки выбора провайдера (`provider`)

Модель указывается в формате `vendor/model` (например, `openai/gpt-4o`, `anthropic/claude-sonnet-4-20250514`).

Аутентификация: `Authorization: Bearer <api-key>`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.chat().sendStream(
    SendChatStreamRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**audio:** `Optional<AudioConfig>` — Настройки аудиовывода при modalities, включающем "audio"; маршрутизатор требует stream: true
    
</dd>
</dl>

<dl>
<dd>

**frequencyPenalty:** `Optional<Double>` — Штраф за частоту токенов (-2.0 до 2.0)
    
</dd>
</dl>

<dl>
<dd>

**imageConfig:** `Optional<ImageConfig>` — Настройки генерации изображений
    
</dd>
</dl>

<dl>
<dd>

**includeReasoning:** `Optional<Boolean>` — Legacy параметр для включения reasoning в ответ
    
</dd>
</dl>

<dl>
<dd>

**logitBias:** `Optional<Map<String, Double>>` — Смещение для определенных токенов
    
</dd>
</dl>

<dl>
<dd>

**logprobs:** `Optional<Boolean>` — Включить логарифмические вероятности
    
</dd>
</dl>

<dl>
<dd>

**maxCompletionTokens:** `Optional<Integer>` — Максимальное количество токенов для completion
    
</dd>
</dl>

<dl>
<dd>

**maxTokens:** `Optional<Integer>` — Максимальное количество токенов для генерации
    
</dd>
</dl>

<dl>
<dd>

**messages:** `Optional<List<ChatMessage>>` — Список сообщений в чате
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, String>>` — Метаданные для прикрепления к запросу
    
</dd>
</dl>

<dl>
<dd>

**modalities:** `Optional<List<String>>` — Модальности вывода ("text", "image", "audio"); для аудиовывода требуется stream: true
    
</dd>
</dl>

<dl>
<dd>

**n:** `Optional<Integer>` — Количество вариантов/изображений для генерации
    
</dd>
</dl>

<dl>
<dd>

**inputReferences:** `Optional<List<Map<String, Object>>>` — Reference images for image-to-image generation. Preserved as a bag compatible with the router.
    
</dd>
</dl>

<dl>
<dd>

**model:** `Optional<String>` — ID модели для использования. Суффиксы :floor/:nitro задают provider.sort «price»/«throughput»; явный provider.sort в теле запроса имеет приоритет.
    
</dd>
</dl>

<dl>
<dd>

**models:** `Optional<List<String>>` — Список моделей для fallback (в порядке приоритета)
    
</dd>
</dl>

<dl>
<dd>

**presencePenalty:** `Optional<Double>` — Штраф за присутствие токенов (-2.0 до 2.0)
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Настройки выбора провайдера
    
</dd>
</dl>

<dl>
<dd>

**reasoning:** `Optional<ReasoningConfig>` — Настройки reasoning режима
    
</dd>
</dl>

<dl>
<dd>

**reasoningEffort:** `Optional<SendChatRequestReasoningEffort>` — Уровень reasoning в формате OpenAI; альтернатива reasoning.effort. Маршрутизатор нормализует оба параметра.
    
</dd>
</dl>

<dl>
<dd>

**responseFormat:** `Optional<ResponseFormat>` — Формат ответа (JSON schema, grammar)
    
</dd>
</dl>

<dl>
<dd>

**seed:** `Optional<Integer>` — Seed для детерминированной генерации
    
</dd>
</dl>

<dl>
<dd>

**stop:** `Optional<List<String>>` — Последовательности остановки генерации
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — Включить streaming режим; маршрутизатор поддерживает аудиовывод только при stream: true
    
</dd>
</dl>

<dl>
<dd>

**streamOptions:** `Optional<StreamOptions>` — Опции для streaming режима
    
</dd>
</dl>

<dl>
<dd>

**debug:** `Optional<ChatDebugOptions>` — Router debug options. Only honored for Chat Completions with stream=true.
    
</dd>
</dl>

<dl>
<dd>

**temperature:** `Optional<Double>` — Температура сэмплирования (0-2)
    
</dd>
</dl>

<dl>
<dd>

**toolChoice:** `Optional<Object>` — Настройки выбора инструментов
    
</dd>
</dl>

<dl>
<dd>

**tools:** `Optional<List<ChatTool>>` — Список доступных инструментов (функций)
    
</dd>
</dl>

<dl>
<dd>

**topLogprobs:** `Optional<Integer>` — Количество топ вероятностей (0-5)
    
</dd>
</dl>

<dl>
<dd>

**topP:** `Optional<Double>` — Nucleus sampling параметр (0-1)
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<String>` — Уникальный идентификатор пользователя
    
</dd>
</dl>

<dl>
<dd>

**verbosity:** `Optional<String>` — Уровень детализации ответа (low/medium/high/max)
    
</dd>
</dl>

<dl>
<dd>

**plugins:** `Optional<Object>` — Плагины (например, web search: [{"id": "web"}])
    
</dd>
</dl>

<dl>
<dd>

**sessionId:** `Optional<String>` — Сквозной идентификатор сессии клиента (пробрасывается в маршрутизатор без преобразования)
    
</dd>
</dl>

<dl>
<dd>

**cacheControl:** `Optional<AnthropicCacheControl>` 

Автоматический кэш промпта (Claude): поставщик ставит точку кэша на последний кэшируемый блок
и сдвигает её по мере роста диалога. Можно сочетать с точками в частях сообщений,
всего не больше четырёх. У ключа с prompt_cache_enabled ставится сервером,
если в запросе нет ни одной пометки кэша.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Containers
<details><summary><code>client.containers.list() -> ContainerList</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает контейнеры учётной записи, созданные через `POST /v1/containers`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().list(
    ListContainersRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**limit:** `Optional<Integer>` — Размер страницы, 1–100, по умолчанию 20
    
</dd>
</dl>

<dl>
<dd>

**after:** `Optional<String>` — Курсор: `last_id` предыдущей страницы
    
</dd>
</dl>

<dl>
<dd>

**order:** `Optional<ListContainersRequestOrder>` — Порядок по времени создания: `desc` (по умолчанию) или `asc`
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.create(request) -> Container</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Создаёт контейнер.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().create(
    CreateContainerRequest
        .builder()
        .name("name")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**name:** `String` — Название контейнера, до 256 символов
    
</dd>
</dl>

<dl>
<dd>

**fileIds:** `Optional<List<String>>` 

Свои файлы Files API (`file_…`), до 20. Они появятся в домашнем каталоге
контейнера при первом запросе с ним
    
</dd>
</dl>

<dl>
<dd>

**expiresAfter:** `Optional<ContainerExpiresAfter>` — Принимается для совместимости: поставщик усыпляет контейнер после 5 минут простоя
    
</dd>
</dl>

<dl>
<dd>

**memoryLimit:** `Optional<String>` — Принимается и сохраняется для совместимости, на песочницу не влияет
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.get(containerId) -> Container</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает контейнер.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().get(
    "container_id",
    GetContainersRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.delete(containerId) -> ContainerDeleted</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Удаляет контейнер: дальше он и его файлы недоступны клиенту (404 в ручках
контейнера и в `/v1/responses`). Песочницу поставщик удаляет сам, через
30 дней после последнего использования.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().delete(
    "container_id",
    DeleteContainersRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Credits
<details><summary><code>client.credits.get() -> CreditsResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает информацию о кредитах пользователя:
общую сумму зачислений, общую сумму списаний и текущий баланс.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.credits().get();
```
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Embeddings
<details><summary><code>client.embeddings.generate(request) -> EmbeddingsResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Генерирует векторные представления (embeddings) для текста.
Совместим с OpenAI Embeddings API — можно использовать любой OpenAI SDK,
указав `base_url: "https://api.zveno.ai/v1"`.

Поддерживает:
- Единичный и batch input (строка или массив строк)
- Выбор формата (float, base64)
- Настройки выбора провайдера (`provider`)

Модель указывается в формате `vendor/model` (например, `openai/text-embedding-3-small`).

Аутентификация: `Authorization: Bearer <api-key>`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.embeddings().generate(
    EmbeddingsRequest
        .builder()
        .model("model")
        .input(new 
            HashMap<String, Object>() {{put("key", "value");
            }})
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — ID модели (например, openai/text-embedding-3-small)
    
</dd>
</dl>

<dl>
<dd>

**input:** `Object` 
    
</dd>
</dl>

<dl>
<dd>

**encodingFormat:** `Optional<String>` — Формат кодирования: float (по умолчанию) или base64
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<String>` — Уникальный идентификатор пользователя
    
</dd>
</dl>

<dl>
<dd>

**dimensions:** `Optional<Integer>` — Количество измерений для embeddings
    
</dd>
</dl>

<dl>
<dd>

**inputType:** `Optional<String>` — Тип входных данных (search_query, search_document, classification, clustering)
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<EmbeddingsProviderPreferences>` — Настройки выбора провайдера
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.embeddings.listModels() -> EmbeddingsModelsListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает список доступных embedding моделей с информацией
о размерности, ценах и поддерживаемых возможностях.

Авторизация не требуется.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.embeddings().listModels(
    ListModelsEmbeddingsRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**search:** `Optional<String>` — Поиск по названию, вендору или описанию
    
</dd>
</dl>

<dl>
<dd>

**modelType:** `Optional<String>` — Фильтр по типу модели
    
</dd>
</dl>

<dl>
<dd>

**sortBy:** `Optional<String>` — Поле сортировки; popularity — по умолчанию, по убыванию (desc). rank устарел и будет удалён в 4.0.0.
    
</dd>
</dl>

<dl>
<dd>

**sortOrder:** `Optional<String>` — Направление сортировки (asc, desc); для popularity по умолчанию desc.
    
</dd>
</dl>

<dl>
<dd>

**page:** `Optional<Integer>` — Номер страницы
    
</dd>
</dl>

<dl>
<dd>

**perPage:** `Optional<Integer>` — Количество на странице (max 100)
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Files
<details><summary><code>client.files.list() -> ListFilesResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает файлы аккаунта от новых к старым.

Курсор — идентификатор последнего файла предыдущей страницы. Его принимают
равнозначные параметры `after` (OpenAI SDK), `after_id` и `page` (Anthropic SDK);
разные значения в одном запросе дают 400. `before_id` и `order=asc` не
поддерживаются (400).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.files().list(
    ListFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**limit:** `Optional<Integer>` — Размер страницы, 1–1000. По умолчанию 20 в формате Anthropic и 1000 в формате OpenAI
    
</dd>
</dl>

<dl>
<dd>

**after:** `Optional<String>` — Курсор OpenAI SDK
    
</dd>
</dl>

<dl>
<dd>

**afterId:** `Optional<String>` — Курсор Anthropic SDK
    
</dd>
</dl>

<dl>
<dd>

**page:** `Optional<String>` — Курсор Anthropic SDK из `next_page`
    
</dd>
</dl>

<dl>
<dd>

**anthropicVersion:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.files.upload(request) -> UploadFilesResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Загружает файл. Тело передаётся потоком, файл появляется в списке только после
успешного ответа.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.files().upload(
    new File("path/to/file"),
    RoutesFileUploadMultipart
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**anthropicVersion:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.files.get(fileId) -> GetFilesResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает метаданные файла.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.files().get(
    "file_id",
    GetFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**fileId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**anthropicVersion:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.files.delete(fileId) -> DeleteFilesResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Удаляет файл у поставщика и из списка аккаунта. Запросы со ссылкой на удалённый
файл получают 404.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.files().delete(
    "file_id",
    DeleteFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**fileId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**anthropicVersion:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.files.getContent(fileId) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает содержимое файла потоком. Скачать можно только файл, созданный
сервисом; загруженный клиентом файл получает 400.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.files().getContent(
    "file_id",
    GetContentFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**fileId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**anthropicVersion:** `Optional<String>` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Generations
<details><summary><code>client.generations.get() -> GenerationResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает метаданные конкретной генерации (API-запроса):
модель, провайдер, токены, стоимость, задержку и статус.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.generations().get(
    GetGenerationsRequest
        .builder()
        .id("id")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**id:** `String` — Идентификатор генерации (usage ID)
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Images
<details><summary><code>client.images.generateStream(request) -> Iterable&amp;lt;ImageGenerationStreamEvent&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Синхронно генерирует изображения. stream=true отдаёт SSE image_generation.* events на том же route.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.images().generateStream(
    GenerateImagesStreamRequest
        .builder()
        .model("model")
        .prompt("prompt")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — Slug модели в формате vendor/model (например, openai/gpt-image-1).
    
</dd>
</dl>

<dl>
<dd>

**prompt:** `String` — Текстовое описание изображения.
    
</dd>
</dl>

<dl>
<dd>

**n:** `Optional<Integer>` — Количество изображений. gpt-image/Seedream: 1-10; Gemini image: 1.
    
</dd>
</dl>

<dl>
<dd>

**seed:** `Optional<Integer>` — Seed для детерминированной генерации, если поддерживается моделью.
    
</dd>
</dl>

<dl>
<dd>

**size:** `Optional<String>` 

Размер «ШxВ» в пикселях, например 1024x640, 1024x1024, 1024x1536, 1536x1024.
Допустимые размеры определяет image_parameters.size модели: exact — размер в подтверждённых границах, enum — значение из списка.
Специальные литералы вроде "auto" допустимы только при наличии в values.
Для моделей с exact/enum size сочетание size с resolution или aspect_ratio даёт 400.
Некоторые модели округляют размер до ближайшего поддерживаемого; учитывайте image_parameters выбранной модели и транспорта.
    
</dd>
</dl>

<dl>
<dd>

**aspectRatio:** `Optional<String>` 

Соотношение сторон, например 1:1, 16:9, 9:16, 21:9; допустимые значения — в image_parameters.aspect_ratio модели.
Для моделей с exact/enum size нельзя сочетать с size: такой запрос даёт 400.
    
</dd>
</dl>

<dl>
<dd>

**resolution:** `Optional<String>` 

Уровень разрешения, например 1K, 2K, 4K, только если он перечислен в image_parameters.resolution модели.
Для моделей с exact/enum size нельзя сочетать с size: такой запрос даёт 400.
    
</dd>
</dl>

<dl>
<dd>

**quality:** `Optional<ImageQuality>` — Качество рендера.
    
</dd>
</dl>

<dl>
<dd>

**background:** `Optional<ImageBackground>` — Фон изображения.
    
</dd>
</dl>

<dl>
<dd>

**outputFormat:** `Optional<ImageOutputFormat>` — Формат результата.
    
</dd>
</dl>

<dl>
<dd>

**outputCompression:** `Optional<Integer>` — Уровень сжатия для lossy форматов (0-100).
    
</dd>
</dl>

<dl>
<dd>

**moderation:** `Optional<ImageModeration>` — Уровень модерации.
    
</dd>
</dl>

<dl>
<dd>

**inputReferences:** `Optional<List<ImageInputReference>>` — Reference images: URL/data URL string или объект {url}.
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — true → SSE stream image_generation.* events.
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Provider preferences for routing, including provider.options passthrough.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.images.generate(request) -> ImageGenerationResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Синхронно генерирует изображения. stream=true отдаёт SSE image_generation.* events на том же route.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.images().generateStream(
    GenerateImagesStreamRequest
        .builder()
        .model("model")
        .prompt("prompt")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — Slug модели в формате vendor/model (например, openai/gpt-image-1).
    
</dd>
</dl>

<dl>
<dd>

**prompt:** `String` — Текстовое описание изображения.
    
</dd>
</dl>

<dl>
<dd>

**n:** `Optional<Integer>` — Количество изображений. gpt-image/Seedream: 1-10; Gemini image: 1.
    
</dd>
</dl>

<dl>
<dd>

**seed:** `Optional<Integer>` — Seed для детерминированной генерации, если поддерживается моделью.
    
</dd>
</dl>

<dl>
<dd>

**size:** `Optional<String>` 

Размер «ШxВ» в пикселях, например 1024x640, 1024x1024, 1024x1536, 1536x1024.
Допустимые размеры определяет image_parameters.size модели: exact — размер в подтверждённых границах, enum — значение из списка.
Специальные литералы вроде "auto" допустимы только при наличии в values.
Для моделей с exact/enum size сочетание size с resolution или aspect_ratio даёт 400.
Некоторые модели округляют размер до ближайшего поддерживаемого; учитывайте image_parameters выбранной модели и транспорта.
    
</dd>
</dl>

<dl>
<dd>

**aspectRatio:** `Optional<String>` 

Соотношение сторон, например 1:1, 16:9, 9:16, 21:9; допустимые значения — в image_parameters.aspect_ratio модели.
Для моделей с exact/enum size нельзя сочетать с size: такой запрос даёт 400.
    
</dd>
</dl>

<dl>
<dd>

**resolution:** `Optional<String>` 

Уровень разрешения, например 1K, 2K, 4K, только если он перечислен в image_parameters.resolution модели.
Для моделей с exact/enum size нельзя сочетать с size: такой запрос даёт 400.
    
</dd>
</dl>

<dl>
<dd>

**quality:** `Optional<ImageQuality>` — Качество рендера.
    
</dd>
</dl>

<dl>
<dd>

**background:** `Optional<ImageBackground>` — Фон изображения.
    
</dd>
</dl>

<dl>
<dd>

**outputFormat:** `Optional<ImageOutputFormat>` — Формат результата.
    
</dd>
</dl>

<dl>
<dd>

**outputCompression:** `Optional<Integer>` — Уровень сжатия для lossy форматов (0-100).
    
</dd>
</dl>

<dl>
<dd>

**moderation:** `Optional<ImageModeration>` — Уровень модерации.
    
</dd>
</dl>

<dl>
<dd>

**inputReferences:** `Optional<List<ImageInputReference>>` — Reference images: URL/data URL string или объект {url}.
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — true → SSE stream image_generation.* events.
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Provider preferences for routing, including provider.options passthrough.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.images.createGeneration(request) -> ImageGenerationResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Тот же запрос, что `POST /v1/images`, по пути OpenAI Images API: сюда шлёт
`client.images.generate()` из OpenAI SDK при `base_url: "https://api.zveno.ai/v1"`.
Тело, ответы и списание совпадают с `POST /v1/images`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.images().createGeneration(
    ImageGenerationRequest
        .builder()
        .model("model")
        .prompt("prompt")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — Slug модели в формате vendor/model (например, openai/gpt-image-1).
    
</dd>
</dl>

<dl>
<dd>

**prompt:** `String` — Текстовое описание изображения.
    
</dd>
</dl>

<dl>
<dd>

**n:** `Optional<Integer>` — Количество изображений. gpt-image/Seedream: 1-10; Gemini image: 1.
    
</dd>
</dl>

<dl>
<dd>

**seed:** `Optional<Integer>` — Seed для детерминированной генерации, если поддерживается моделью.
    
</dd>
</dl>

<dl>
<dd>

**size:** `Optional<String>` 

Размер «ШxВ» в пикселях, например 1024x640, 1024x1024, 1024x1536, 1536x1024.
Допустимые размеры определяет image_parameters.size модели: exact — размер в подтверждённых границах, enum — значение из списка.
Специальные литералы вроде "auto" допустимы только при наличии в values.
Для моделей с exact/enum size сочетание size с resolution или aspect_ratio даёт 400.
Некоторые модели округляют размер до ближайшего поддерживаемого; учитывайте image_parameters выбранной модели и транспорта.
    
</dd>
</dl>

<dl>
<dd>

**aspectRatio:** `Optional<String>` 

Соотношение сторон, например 1:1, 16:9, 9:16, 21:9; допустимые значения — в image_parameters.aspect_ratio модели.
Для моделей с exact/enum size нельзя сочетать с size: такой запрос даёт 400.
    
</dd>
</dl>

<dl>
<dd>

**resolution:** `Optional<String>` 

Уровень разрешения, например 1K, 2K, 4K, только если он перечислен в image_parameters.resolution модели.
Для моделей с exact/enum size нельзя сочетать с size: такой запрос даёт 400.
    
</dd>
</dl>

<dl>
<dd>

**quality:** `Optional<ImageQuality>` — Качество рендера.
    
</dd>
</dl>

<dl>
<dd>

**background:** `Optional<ImageBackground>` — Фон изображения.
    
</dd>
</dl>

<dl>
<dd>

**outputFormat:** `Optional<ImageOutputFormat>` — Формат результата.
    
</dd>
</dl>

<dl>
<dd>

**outputCompression:** `Optional<Integer>` — Уровень сжатия для lossy форматов (0-100).
    
</dd>
</dl>

<dl>
<dd>

**moderation:** `Optional<ImageModeration>` — Уровень модерации.
    
</dd>
</dl>

<dl>
<dd>

**inputReferences:** `Optional<List<ImageInputReference>>` — Reference images: URL/data URL string или объект {url}.
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Optional<Boolean>` — true → SSE stream image_generation.* events.
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Provider preferences for routing, including provider.options passthrough.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Key
<details><summary><code>client.key.get() -> KeyResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает лимит, расход текущего API-ключа и баланс аккаунта.
Все денежные суммы — числа JSON в рублях, currency = RUB.
Дневные, недельные и месячные окна расхода считаются по Москве (Europe/Moscow).
Без лимита limit и limit_remaining равны null.
Доступен при исчерпанном бюджете ключа.

Аутентификация: Authorization: Bearer <api-key>.
При входе по JWT возвращает 401, error.metadata.reason = api_key_required.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.key().get();
```
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Messages
<details><summary><code>client.messages.sendStream(request) -> Iterable&amp;lt;AnthropicMessagesStreamEvent&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Создает запрос к LLM-модели через Anthropic Messages API.
Совместим с Anthropic SDK и Claude Code — можно использовать любой Anthropic SDK,
указав `base_url: "https://api.zveno.ai"`.

Поддерживает:
- Обычный и streaming (`stream: true`) режимы
- Tool use (function calling)
- Vision (изображения в сообщениях)
- Extended thinking
- Prompt caching (`cache_control`)
- Computer use tools
- Автоматический failover между провайдерами

Модель указывается в формате `vendor/model` (например, `anthropic/claude-sonnet-4-20250514`).

Аутентификация: `Authorization: Bearer <api-key>` или `x-api-key: <api-key>`.
Заголовок `x-api-key` автоматически нормализуется для совместимости
с Claude Code и Anthropic SDK.

Тело запроса проксируется к провайдеру без конвертации формата,
единственное преобразование — замена поля `model` на provider-specific ID.
При включённой Маске дополнительно выполняются преобразования,
описанные в поле maska_enabled ключа API.

Ошибки возвращаются в формате Anthropic:
`{"type": "error", "error": {"type": "<error_type>", "message": "<message>"}}`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.messages().sendStream(
    SendMessagesStreamRequest
        .builder()
        .model("model")
        .maxTokens(1)
        .messages(
            new ArrayList<AnthropicMessage>()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — ID модели (например, "anthropic/claude-sonnet-4-20250514"). Суффиксы :floor/:nitro задают provider.sort «price»/«throughput»; явный provider.sort в теле запроса имеет приоритет.
    
</dd>
</dl>

<dl>
<dd>

**messages:** `List<AnthropicMessage>` — Список сообщений
    
</dd>
</dl>

<dl>
<dd>

**maxTokens:** `Integer` — Максимальное количество выходных токенов
    
</dd>
</dl>

<dl>
<dd>

**system:** `Optional<Object>` — Системный промпт — строка или массив AnthropicSystemBlock
    
</dd>
</dl>

<dl>
<dd>

**temperature:** `Optional<Double>` — Температура (0-1)
    
</dd>
</dl>

<dl>
<dd>

**topP:** `Optional<Double>` — Top-p sampling (0-1)
    
</dd>
</dl>

<dl>
<dd>

**topK:** `Optional<Integer>` — Top-k sampling
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — Включить streaming
    
</dd>
</dl>

<dl>
<dd>

**stopSequences:** `Optional<List<String>>` — Последовательности остановки
    
</dd>
</dl>

<dl>
<dd>

**tools:** `Optional<List<AnthropicTool>>` — Инструменты
    
</dd>
</dl>

<dl>
<dd>

**toolChoice:** `Optional<AnthropicToolChoice>` — Настройки выбора инструмента
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<AnthropicRequestMetadata>` — Метаданные запроса
    
</dd>
</dl>

<dl>
<dd>

**thinking:** `Optional<AnthropicThinkingConfig>` — Настройки extended thinking
    
</dd>
</dl>

<dl>
<dd>

**cacheControl:** `Optional<AnthropicCacheControl>` 
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` 
    
</dd>
</dl>

<dl>
<dd>

**models:** `Optional<List<String>>` — Запасные модели по порядку. Вместе с fallbacks не больше трёх
    
</dd>
</dl>

<dl>
<dd>

**fallbacks:** `Optional<List<AnthropicFallback>>` — Запасные модели в формате Anthropic. Вместе с models не больше трёх
    
</dd>
</dl>

<dl>
<dd>

**plugins:** `Optional<Object>` — Плагины, например веб-поиск
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.messages.send(request) -> AnthropicMessagesResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Создает запрос к LLM-модели через Anthropic Messages API.
Совместим с Anthropic SDK и Claude Code — можно использовать любой Anthropic SDK,
указав `base_url: "https://api.zveno.ai"`.

Поддерживает:
- Обычный и streaming (`stream: true`) режимы
- Tool use (function calling)
- Vision (изображения в сообщениях)
- Extended thinking
- Prompt caching (`cache_control`)
- Computer use tools
- Автоматический failover между провайдерами

Модель указывается в формате `vendor/model` (например, `anthropic/claude-sonnet-4-20250514`).

Аутентификация: `Authorization: Bearer <api-key>` или `x-api-key: <api-key>`.
Заголовок `x-api-key` автоматически нормализуется для совместимости
с Claude Code и Anthropic SDK.

Тело запроса проксируется к провайдеру без конвертации формата,
единственное преобразование — замена поля `model` на provider-specific ID.
При включённой Маске дополнительно выполняются преобразования,
описанные в поле maska_enabled ключа API.

Ошибки возвращаются в формате Anthropic:
`{"type": "error", "error": {"type": "<error_type>", "message": "<message>"}}`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.messages().sendStream(
    SendMessagesStreamRequest
        .builder()
        .model("model")
        .maxTokens(1)
        .messages(
            new ArrayList<AnthropicMessage>()
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — ID модели (например, "anthropic/claude-sonnet-4-20250514"). Суффиксы :floor/:nitro задают provider.sort «price»/«throughput»; явный provider.sort в теле запроса имеет приоритет.
    
</dd>
</dl>

<dl>
<dd>

**messages:** `List<AnthropicMessage>` — Список сообщений
    
</dd>
</dl>

<dl>
<dd>

**maxTokens:** `Integer` — Максимальное количество выходных токенов
    
</dd>
</dl>

<dl>
<dd>

**system:** `Optional<Object>` — Системный промпт — строка или массив AnthropicSystemBlock
    
</dd>
</dl>

<dl>
<dd>

**temperature:** `Optional<Double>` — Температура (0-1)
    
</dd>
</dl>

<dl>
<dd>

**topP:** `Optional<Double>` — Top-p sampling (0-1)
    
</dd>
</dl>

<dl>
<dd>

**topK:** `Optional<Integer>` — Top-k sampling
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — Включить streaming
    
</dd>
</dl>

<dl>
<dd>

**stopSequences:** `Optional<List<String>>` — Последовательности остановки
    
</dd>
</dl>

<dl>
<dd>

**tools:** `Optional<List<AnthropicTool>>` — Инструменты
    
</dd>
</dl>

<dl>
<dd>

**toolChoice:** `Optional<AnthropicToolChoice>` — Настройки выбора инструмента
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<AnthropicRequestMetadata>` — Метаданные запроса
    
</dd>
</dl>

<dl>
<dd>

**thinking:** `Optional<AnthropicThinkingConfig>` — Настройки extended thinking
    
</dd>
</dl>

<dl>
<dd>

**cacheControl:** `Optional<AnthropicCacheControl>` 
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` 
    
</dd>
</dl>

<dl>
<dd>

**models:** `Optional<List<String>>` — Запасные модели по порядку. Вместе с fallbacks не больше трёх
    
</dd>
</dl>

<dl>
<dd>

**fallbacks:** `Optional<List<AnthropicFallback>>` — Запасные модели в формате Anthropic. Вместе с models не больше трёх
    
</dd>
</dl>

<dl>
<dd>

**plugins:** `Optional<Object>` — Плагины, например веб-поиск
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Models
<details><summary><code>client.models.list() -> ModelsListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает список доступных LLM-моделей в формате, совместимом с OpenAI Models API.
Авторизация не требуется.

Поддерживает:
- Поиск по названию, вендору и описанию (`search`)
- Фильтрацию по типу модели (`model_type`: chat, audio_transcription, video_generation, image_generation, embeddings)
- Фильтрацию по выходным модальностям (`output_modality`: text, image, audio, embeddings, video)
- Гибкую сортировку (по цене, контексту, рейтингу и др.)
- Пагинацию

Каждая модель содержит информацию о вендоре, контекстном окне,
поддерживаемых модальностях, ценах и возможностях (tool use, vision, streaming и др.).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.models().list(
    ListModelsRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**search:** `Optional<String>` — Поиск по названию, вендору или описанию
    
</dd>
</dl>

<dl>
<dd>

**modelType:** `Optional<String>` 

Фильтр по типу модели (chat, audio_transcription, video_generation, image_generation, embeddings); другое значение — 400.
Без фильтра возвращаются только chat и audio_transcription.
Модели embeddings отдаются только по model_type=embeddings; тот же список — в GET /v1/embeddings/models.
    
</dd>
</dl>

<dl>
<dd>

**outputModality:** `Optional<String>` 

Фильтр по выходным модальностям (text, image, audio, embeddings, video), значения через запятую; неизвестное значение — 400.
Подходит модель, у которой есть хотя бы одна из перечисленных модальностей.
Модели с неизвестными модальностями фильтр не возвращает.
    
</dd>
</dl>

<dl>
<dd>

**sortBy:** `Optional<String>` — Поле для сортировки (name, display_name, vendor, context_length, price, avg_price, created_at, input_price, output_price, rank, popularity). popularity — по умолчанию, по убыванию (desc). rank устарел и будет удалён в 4.0.0.
    
</dd>
</dl>

<dl>
<dd>

**sortOrder:** `Optional<String>` — Направление сортировки (asc, desc); для popularity по умолчанию desc.
    
</dd>
</dl>

<dl>
<dd>

**page:** `Optional<Integer>` — Номер страницы
    
</dd>
</dl>

<dl>
<dd>

**perPage:** `Optional<Integer>` — Количество на странице (max 100)
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.models.listProviders(vendor, model) -> ModelProvidersResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает список провайдеров для конкретной модели с информацией
о ценах, поддерживаемых возможностях (streaming, tool use) и статусе.

Путь: `/v1/models/{vendor}/{model}/providers`
(например, `/v1/models/anthropic/claude-sonnet-4-20250514/providers`).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.models().listProviders(
    "vendor",
    "model",
    ListProvidersModelsRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**vendor:** `String` — Вендор модели (например, "openai", "anthropic", "google")
    
</dd>
</dl>

<dl>
<dd>

**model:** `String` — Название модели (например, "gpt-4o", "claude-sonnet-4-20250514")
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Moderations
<details><summary><code>client.moderations.create(request) -> ModerationResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Модерация контента
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.moderations().create(
    ModerationRequest
        .builder()
        .input(new 
            HashMap<String, Object>() {{put("key", "value");
            }})
        .model("model")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**input:** `Object` 
    
</dd>
</dl>

<dl>
<dd>

**model:** `String` — ID модели модерации
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Rerank
<details><summary><code>client.rerank.rerank(request) -> RerankResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Ранжирует документы по релевантности поисковому запросу.
Принимает строки или объекты с текстом и/или изображением.
Результаты отсортированы по убыванию релевантности.
usage.cost — фактически списанная сумма в рублях.

Ошибки 400: error.metadata.reason = empty_documents при пустом списке;
top_n_out_of_range, если top_n меньше 1 или больше количества документов.

Аутентификация: Authorization: Bearer <api-key>.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.rerank().rerank(
    RerankRequest
        .builder()
        .model("model")
        .query("query")
        .documents(
            Arrays.asList(
                RerankRequestDocumentsItem.of("documents")
            )
        )
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `String` — ID модели в формате vendor/model.
    
</dd>
</dl>

<dl>
<dd>

**query:** `String` — Поисковый запрос.
    
</dd>
</dl>

<dl>
<dd>

**documents:** `List<RerankRequestDocumentsItem>` — Непустой список строк или документов с текстом и/или изображением.
    
</dd>
</dl>

<dl>
<dd>

**topN:** `Optional<Integer>` — Число результатов: от 1 до количества входных документов включительно.
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Настройки выбора провайдера.
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Responses
<details><summary><code>client.responses.sendStream(request) -> Iterable&amp;lt;ResponsesStreamEvent&amp;gt;</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Создает response запрос к LLM-модели через OpenAI Responses API.
Совместим с OpenAI Responses API — можно использовать любой OpenAI SDK,
указав `base_url: "https://api.zveno.ai/v1"`.

Поддерживает:
- Текстовый, массивный и multi-turn input
- Обычный и streaming (`stream: true`) режимы
- Function calling / tool use
- Structured output (JSON schema)
- Reasoning (extended thinking)
- Мульти-модельный fallback (`models: [...]`)
- Настройки выбора провайдера (`provider`)

Запросы без состояния: ответы и диалоги не хранятся. Многоходовой диалог передаётся целиком в `input`.
400 до списания: `previous_response_id` (непустой), элементы `item_reference`, `store: true`,
`background: true`, `conversation`, `stream_options`, `prompt`.

Инструменты: `function`, `custom`, `namespace` (только с функциями внутри) и `web_search`.
Другие типы, в том числе внутри `namespace` и в `tool_choice`, дают 400 до списания.
В массивах `file_ids` допускаются только свои файлы (`file_…`), чужой или неизвестный id — 404.

Модель указывается в формате `vendor/model` (например, `openai/gpt-4o`, `anthropic/claude-sonnet-4-20250514`).

Аутентификация: `Authorization: Bearer <api-key>`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.responses().sendStream(
    SendResponsesStreamRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `Optional<String>` — ID модели (например, "openai/gpt-4o"). Суффиксы :floor/:nitro задают provider.sort «price»/«throughput»; явный provider.sort в теле запроса имеет приоритет.
    
</dd>
</dl>

<dl>
<dd>

**input:** `Optional<Object>` — Строка, массив input items или null
    
</dd>
</dl>

<dl>
<dd>

**instructions:** `Optional<String>` — Системные инструкции
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — Включить streaming режим
    
</dd>
</dl>

<dl>
<dd>

**maxOutputTokens:** `Optional<Integer>` — Лимит выходных токенов
    
</dd>
</dl>

<dl>
<dd>

**temperature:** `Optional<Double>` — Температура (0-2)
    
</dd>
</dl>

<dl>
<dd>

**topP:** `Optional<Double>` — Nucleus sampling (0-1)
    
</dd>
</dl>

<dl>
<dd>

**tools:** `Optional<Object>` — Инструменты (tools)
    
</dd>
</dl>

<dl>
<dd>

**toolChoice:** `Optional<Object>` — Выбор инструмента ("auto", "required", "none" или объект)
    
</dd>
</dl>

<dl>
<dd>

**text:** `Optional<ResponsesTextConfig>` — Конфигурация текстового ответа (structured output)
    
</dd>
</dl>

<dl>
<dd>

**reasoning:** `Optional<ResponsesReasoningConfig>` — Настройки reasoning
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, String>>` — Метаданные запроса
    
</dd>
</dl>

<dl>
<dd>

**store:** `Optional<Boolean>` — Ответы не хранятся: допустимо только false, true даёт 400
    
</dd>
</dl>

<dl>
<dd>

**include:** `Optional<List<String>>` — Дополнительные поля ответа (usage, reasoning.encrypted_content, etc.)
    
</dd>
</dl>

<dl>
<dd>

**previousResponseId:** `Optional<String>` — Не поддерживается: запросы без состояния, передавайте весь диалог в input. Непустое значение даёт 400
    
</dd>
</dl>

<dl>
<dd>

**truncation:** `Optional<SendResponsesStreamRequestTruncation>` — Обрезка длинного контекста — "auto" или "disabled"
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<String>` — Идентификатор пользователя
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Настройки выбора провайдера
    
</dd>
</dl>

<dl>
<dd>

**models:** `Optional<List<String>>` — Модели для fallback (в порядке приоритета)
    
</dd>
</dl>

<dl>
<dd>

**verbosity:** `Optional<String>` — Уровень детализации ответа
    
</dd>
</dl>

<dl>
<dd>

**plugins:** `Optional<Object>` — Плагины (например, web search: [{"id": "web"}])
    
</dd>
</dl>

<dl>
<dd>

**cacheControl:** `Optional<AnthropicCacheControl>` 

Автоматический кэш промпта (Claude): поставщик ставит точку кэша на последний кэшируемый блок.
Явная точка в элементе input — prompt_cache_breakpoint: true у части input_text (срок 5 минут).
У ключа с prompt_cache_enabled ставится сервером, если в запросе нет ни одной пометки кэша.
    
</dd>
</dl>

<dl>
<dd>

**parallelToolCalls:** `Optional<Boolean>` — Разрешить модели несколько вызовов функций за ход
    
</dd>
</dl>

<dl>
<dd>

**promptCacheKey:** `Optional<String>` 

Ключ кэша промпта. Это же id сессии песочницы: запросы с одним ключом попадают в один контейнер учётной записи.
Другие учётные записи этот контейнер не видят, даже назвав тот же ключ
    
</dd>
</dl>

<dl>
<dd>

**sessionId:** `Optional<String>` 

Id сессии: держит запросы на одном провайдере ради кэша и задаёт контейнер песочницы (как prompt_cache_key).
Заголовок x-session-id равносилен полю; поле важнее заголовка
    
</dd>
</dl>

<dl>
<dd>

**promptCacheOptions:** `Optional<Map<String, Object>>` — Настройки кэша промпта поставщика, передаются как есть
    
</dd>
</dl>

<dl>
<dd>

**safetyIdentifier:** `Optional<String>` — Стабильный идентификатор конечного пользователя клиента для политик безопасности провайдера
    
</dd>
</dl>

<dl>
<dd>

**maxToolCalls:** `Optional<Integer>` — Предел шагов встроенных инструментов за ответ
    
</dd>
</dl>

<dl>
<dd>

**stopServerToolsWhen:** `Optional<Object>` — Условие остановки встроенных инструментов, передаётся как есть
    
</dd>
</dl>

<dl>
<dd>

**topLogprobs:** `Optional<Integer>` — Сколько альтернатив токена вернуть в logprobs (0–20)
    
</dd>
</dl>

<dl>
<dd>

**contextManagement:** `Optional<Object>` — Управление контекстом (компакция), передаётся как есть; работает у моделей, которые это поддерживают
    
</dd>
</dl>

<dl>
<dd>

**modalities:** `Optional<List<String>>` — Модальности ответа, например ["text", "image"]
    
</dd>
</dl>

<dl>
<dd>

**imageConfig:** `Optional<Map<String, Object>>` — Параметры генерации изображения у моделей с выводом картинок, передаются как есть
    
</dd>
</dl>

<dl>
<dd>

**topK:** `Optional<Integer>` — Top-k sampling
    
</dd>
</dl>

<dl>
<dd>

**frequencyPenalty:** `Optional<Double>` — Штраф за частоту токенов
    
</dd>
</dl>

<dl>
<dd>

**presencePenalty:** `Optional<Double>` — Штраф за присутствие токенов
    
</dd>
</dl>

<dl>
<dd>

**stop:** `Optional<SendResponsesStreamRequestStop>` — Стоп-последовательности: строка или массив строк
    
</dd>
</dl>

<dl>
<dd>

**background:** `Optional<Boolean>` — Не поддерживается: фонового режима нет. true даёт 400
    
</dd>
</dl>

<dl>
<dd>

**conversation:** `Optional<Object>` — Не поддерживается: диалоги не хранятся. Любое значение, кроме null, даёт 400
    
</dd>
</dl>

<dl>
<dd>

**streamOptions:** `Optional<Object>` — Не поддерживается: любое значение, кроме null, даёт 400
    
</dd>
</dl>

<dl>
<dd>

**prompt:** `Optional<Object>` — Не поддерживается: сохранённых шаблонов промптов нет. Любое значение, кроме null, даёт 400
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.responses.send(request) -> ResponsesResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Создает response запрос к LLM-модели через OpenAI Responses API.
Совместим с OpenAI Responses API — можно использовать любой OpenAI SDK,
указав `base_url: "https://api.zveno.ai/v1"`.

Поддерживает:
- Текстовый, массивный и multi-turn input
- Обычный и streaming (`stream: true`) режимы
- Function calling / tool use
- Structured output (JSON schema)
- Reasoning (extended thinking)
- Мульти-модельный fallback (`models: [...]`)
- Настройки выбора провайдера (`provider`)

Запросы без состояния: ответы и диалоги не хранятся. Многоходовой диалог передаётся целиком в `input`.
400 до списания: `previous_response_id` (непустой), элементы `item_reference`, `store: true`,
`background: true`, `conversation`, `stream_options`, `prompt`.

Инструменты: `function`, `custom`, `namespace` (только с функциями внутри) и `web_search`.
Другие типы, в том числе внутри `namespace` и в `tool_choice`, дают 400 до списания.
В массивах `file_ids` допускаются только свои файлы (`file_…`), чужой или неизвестный id — 404.

Модель указывается в формате `vendor/model` (например, `openai/gpt-4o`, `anthropic/claude-sonnet-4-20250514`).

Аутентификация: `Authorization: Bearer <api-key>`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.responses().sendStream(
    SendResponsesStreamRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**model:** `Optional<String>` — ID модели (например, "openai/gpt-4o"). Суффиксы :floor/:nitro задают provider.sort «price»/«throughput»; явный provider.sort в теле запроса имеет приоритет.
    
</dd>
</dl>

<dl>
<dd>

**input:** `Optional<Object>` — Строка, массив input items или null
    
</dd>
</dl>

<dl>
<dd>

**instructions:** `Optional<String>` — Системные инструкции
    
</dd>
</dl>

<dl>
<dd>

**stream:** `Boolean` — Включить streaming режим
    
</dd>
</dl>

<dl>
<dd>

**maxOutputTokens:** `Optional<Integer>` — Лимит выходных токенов
    
</dd>
</dl>

<dl>
<dd>

**temperature:** `Optional<Double>` — Температура (0-2)
    
</dd>
</dl>

<dl>
<dd>

**topP:** `Optional<Double>` — Nucleus sampling (0-1)
    
</dd>
</dl>

<dl>
<dd>

**tools:** `Optional<Object>` — Инструменты (tools)
    
</dd>
</dl>

<dl>
<dd>

**toolChoice:** `Optional<Object>` — Выбор инструмента ("auto", "required", "none" или объект)
    
</dd>
</dl>

<dl>
<dd>

**text:** `Optional<ResponsesTextConfig>` — Конфигурация текстового ответа (structured output)
    
</dd>
</dl>

<dl>
<dd>

**reasoning:** `Optional<ResponsesReasoningConfig>` — Настройки reasoning
    
</dd>
</dl>

<dl>
<dd>

**metadata:** `Optional<Map<String, String>>` — Метаданные запроса
    
</dd>
</dl>

<dl>
<dd>

**store:** `Optional<Boolean>` — Ответы не хранятся: допустимо только false, true даёт 400
    
</dd>
</dl>

<dl>
<dd>

**include:** `Optional<List<String>>` — Дополнительные поля ответа (usage, reasoning.encrypted_content, etc.)
    
</dd>
</dl>

<dl>
<dd>

**previousResponseId:** `Optional<String>` — Не поддерживается: запросы без состояния, передавайте весь диалог в input. Непустое значение даёт 400
    
</dd>
</dl>

<dl>
<dd>

**truncation:** `Optional<SendResponsesRequestTruncation>` — Обрезка длинного контекста — "auto" или "disabled"
    
</dd>
</dl>

<dl>
<dd>

**user:** `Optional<String>` — Идентификатор пользователя
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<ProviderPreferences>` — Настройки выбора провайдера
    
</dd>
</dl>

<dl>
<dd>

**models:** `Optional<List<String>>` — Модели для fallback (в порядке приоритета)
    
</dd>
</dl>

<dl>
<dd>

**verbosity:** `Optional<String>` — Уровень детализации ответа
    
</dd>
</dl>

<dl>
<dd>

**plugins:** `Optional<Object>` — Плагины (например, web search: [{"id": "web"}])
    
</dd>
</dl>

<dl>
<dd>

**cacheControl:** `Optional<AnthropicCacheControl>` 

Автоматический кэш промпта (Claude): поставщик ставит точку кэша на последний кэшируемый блок.
Явная точка в элементе input — prompt_cache_breakpoint: true у части input_text (срок 5 минут).
У ключа с prompt_cache_enabled ставится сервером, если в запросе нет ни одной пометки кэша.
    
</dd>
</dl>

<dl>
<dd>

**parallelToolCalls:** `Optional<Boolean>` — Разрешить модели несколько вызовов функций за ход
    
</dd>
</dl>

<dl>
<dd>

**promptCacheKey:** `Optional<String>` 

Ключ кэша промпта. Это же id сессии песочницы: запросы с одним ключом попадают в один контейнер учётной записи.
Другие учётные записи этот контейнер не видят, даже назвав тот же ключ
    
</dd>
</dl>

<dl>
<dd>

**sessionId:** `Optional<String>` 

Id сессии: держит запросы на одном провайдере ради кэша и задаёт контейнер песочницы (как prompt_cache_key).
Заголовок x-session-id равносилен полю; поле важнее заголовка
    
</dd>
</dl>

<dl>
<dd>

**promptCacheOptions:** `Optional<Map<String, Object>>` — Настройки кэша промпта поставщика, передаются как есть
    
</dd>
</dl>

<dl>
<dd>

**safetyIdentifier:** `Optional<String>` — Стабильный идентификатор конечного пользователя клиента для политик безопасности провайдера
    
</dd>
</dl>

<dl>
<dd>

**maxToolCalls:** `Optional<Integer>` — Предел шагов встроенных инструментов за ответ
    
</dd>
</dl>

<dl>
<dd>

**stopServerToolsWhen:** `Optional<Object>` — Условие остановки встроенных инструментов, передаётся как есть
    
</dd>
</dl>

<dl>
<dd>

**topLogprobs:** `Optional<Integer>` — Сколько альтернатив токена вернуть в logprobs (0–20)
    
</dd>
</dl>

<dl>
<dd>

**contextManagement:** `Optional<Object>` — Управление контекстом (компакция), передаётся как есть; работает у моделей, которые это поддерживают
    
</dd>
</dl>

<dl>
<dd>

**modalities:** `Optional<List<String>>` — Модальности ответа, например ["text", "image"]
    
</dd>
</dl>

<dl>
<dd>

**imageConfig:** `Optional<Map<String, Object>>` — Параметры генерации изображения у моделей с выводом картинок, передаются как есть
    
</dd>
</dl>

<dl>
<dd>

**topK:** `Optional<Integer>` — Top-k sampling
    
</dd>
</dl>

<dl>
<dd>

**frequencyPenalty:** `Optional<Double>` — Штраф за частоту токенов
    
</dd>
</dl>

<dl>
<dd>

**presencePenalty:** `Optional<Double>` — Штраф за присутствие токенов
    
</dd>
</dl>

<dl>
<dd>

**stop:** `Optional<SendResponsesRequestStop>` — Стоп-последовательности: строка или массив строк
    
</dd>
</dl>

<dl>
<dd>

**background:** `Optional<Boolean>` — Не поддерживается: фонового режима нет. true даёт 400
    
</dd>
</dl>

<dl>
<dd>

**conversation:** `Optional<Object>` — Не поддерживается: диалоги не хранятся. Любое значение, кроме null, даёт 400
    
</dd>
</dl>

<dl>
<dd>

**streamOptions:** `Optional<Object>` — Не поддерживается: любое значение, кроме null, даёт 400
    
</dd>
</dl>

<dl>
<dd>

**prompt:** `Optional<Object>` — Не поддерживается: сохранённых шаблонов промптов нет. Любое значение, кроме null, даёт 400
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Videos
<details><summary><code>client.videos.create(request) -> VideoJobResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Отправляет асинхронный запрос на генерацию видео. Стоимость удерживается
на балансе при создании задачи; нехватка средств — 402.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.videos().create(
    CreateVideoRequest
        .builder()
        .model("model")
        .prompt("prompt")
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**idempotencyKey:** `Optional<String>` 

Необязательный ключ повтора, до 255 символов, в пределах пользователя.
Повтор с тем же ключом и тем же телом возвращает 202 с той же задачей:
без второй задачи, резерва и списания. С другим телом — 409
metadata.reason=idempotency_key_reused. Ключ хранится 24 часа.
Без заголовка каждый запрос создаёт новую задачу.
    
</dd>
</dl>

<dl>
<dd>

**model:** `String` — Slug модели в формате vendor/model (например, google/veo-3.0, openai/sora-2). Обязательное поле
    
</dd>
</dl>

<dl>
<dd>

**prompt:** `String` — Текстовое описание видео. Обязательное поле (VideoGenerationRequest.required = [prompt, model])
    
</dd>
</dl>

<dl>
<dd>

**duration:** `Optional<Integer>` — Длительность в секундах. Допустимые значения см. в supported_durations модели
    
</dd>
</dl>

<dl>
<dd>

**resolution:** `Optional<String>` — Разрешение (480p, 720p, 1080p, 1K, 2K, 4K)
    
</dd>
</dl>

<dl>
<dd>

**aspectRatio:** `Optional<String>` — Соотношение сторон (16:9, 9:16, 1:1, 4:3, 3:4, 21:9, 9:21)
    
</dd>
</dl>

<dl>
<dd>

**size:** `Optional<String>` — Точные пиксельные размеры WIDTHxHEIGHT. Допустимые см. в supported_sizes модели
    
</dd>
</dl>

<dl>
<dd>

**frameImages:** `Optional<List<VideoFrameImage>>` — Keyframe-изображения (first_frame/last_frame) для image-to-video interpolation
    
</dd>
</dl>

<dl>
<dd>

**inputReferences:** `Optional<List<VideoInputReference>>` — Референсы (изображения или видео) для guide общей стилистики, персонажа или движения
    
</dd>
</dl>

<dl>
<dd>

**generateAudio:** `Optional<Boolean>` — Генерировать ли аудиодорожку. Default: capability flag generate_audio модели
    
</dd>
</dl>

<dl>
<dd>

**seed:** `Optional<Integer>` — Seed для детерминированной генерации (не гарантируется всеми провайдерами)
    
</dd>
</dl>

<dl>
<dd>

**provider:** `Optional<VideoProviderConfig>` — Provider-specific passthrough конфигурация
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.videos.listModels() -> VideoModelsListResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Каталог доступных видеомоделей. Публичный (auth не требуется), как и /v1/models. Модели упорядочены по popularity_users_30d desc, затем created_at desc, затем slug asc. Status codes: 200, 500
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.videos().listModels();
```
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.videos.get(id) -> VideoJobResponse</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает текущий статус и результат задачи видеогенерации. Status codes for GET /videos/{jobId}: 200, 401, 404, 500
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.videos().get(
    "id",
    GetVideosRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**id:** `String` — Public ID job'а (формат vj_<uuid>)
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.videos.getContent(id) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Стримит содержимое своей задачи: 200/206; неготовая, истёкшая или чужая — 404.
Range поддерживает 206 и 416. error.code числовой и совпадает с HTTP status.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.videos().getContent(
    "id",
    GetContentVideosRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**id:** `String` — Public ID job'а (формат vj_<uuid>)
    
</dd>
</dl>

<dl>
<dd>

**index:** `Optional<Integer>` — Индекс видео. По умолчанию 0; сейчас поддерживается только 0, иначе 400.
    
</dd>
</dl>

<dl>
<dd>

**range:** `Optional<String>` — Range-заголовок для частичной загрузки
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

## Containers Files
<details><summary><code>client.containers.files.list(containerId) -> ContainerFileList</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает файлы контейнера.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().files().list(
    "container_id",
    ListFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**limit:** `Optional<Integer>` — Размер страницы, 1–1000, по умолчанию 100
    
</dd>
</dl>

<dl>
<dd>

**after:** `Optional<String>` — Курсор: `last_id` предыдущей страницы
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.files.upload(containerId, request) -> ContainerFile</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Добавляет файл в контейнер: новый файл (multipart `file`) сохраняется в Files
API учётной записи (лимиты Files API), либо берётся свой `file_id`. Файл
появится в домашнем каталоге при следующем запросе с этим контейнером под
именем `<последние 8 символов id>-<имя файла>`; до этого его нет в списке
файлов контейнера. Только для контейнеров, созданных через `POST /v1/containers`.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().files().upload(
    "container_id",
    Optional.empty(),
    RoutesContainerFileUploadMultipart
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.files.get(containerId, fileId) -> ContainerFile</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Возвращает метаданные файла контейнера.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().files().get(
    "container_id",
    "file_id",
    GetFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**fileId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.files.delete(containerId, fileId) -> ContainerFileDeleted</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Скрывает файл: он пропадает из списка и метаданных, содержимое больше не
отдаётся. Удалить файл внутри песочницы поставщик не даёт: модель видит его,
пока он не истечёт (30 дней после последнего использования контейнера).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().files().delete(
    "container_id",
    "file_id",
    DeleteFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**fileId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.files.getContent(containerId, fileId) -> InputStream</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Отдаёт содержимое файла контейнера потоком.
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().files().getContent(
    "container_id",
    "file_id",
    GetContentFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**fileId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

<details><summary><code>client.containers.files.promote(containerId, fileId) -> OpenAiFile</code></summary>
<dl>
<dd>

#### 📝 Description

<dl>
<dd>

<dl>
<dd>

Сохраняет копию файла контейнера в Files API учётной записи. Новый файл
(`file_…`) можно скачать через `GET /v1/files/{file_id}/content` и подключать
к запросам. Копия входит в лимиты Files API (100 файлов и 500 МБ на учётную
запись, превышение — 400).
</dd>
</dl>
</dd>
</dl>

#### 🔌 Usage

<dl>
<dd>

<dl>
<dd>

```java
client.containers().files().promote(
    "container_id",
    "file_id",
    PromoteFilesRequest
        .builder()
        .build()
);
```
</dd>
</dl>
</dd>
</dl>

#### ⚙️ Parameters

<dl>
<dd>

<dl>
<dd>

**containerId:** `String` 
    
</dd>
</dl>

<dl>
<dd>

**fileId:** `String` 
    
</dd>
</dl>
</dd>
</dl>


</dd>
</dl>
</details>

