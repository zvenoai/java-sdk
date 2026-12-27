# ZvenoAI SDK для Java

[English](https://github.com/zvenoai/java-sdk/blob/main/README.en.md) · [Справочник методов](https://github.com/zvenoai/java-sdk/blob/main/REFERENCE.md)

Официальный SDK [ZvenoAI](https://zveno.ai): сотни моделей (Claude, GPT, Gemini, DeepSeek, Qwen и другие) через один ключ, оплата в рублях. Типизированный клиент для всех публичных методов API: чат, Responses, Anthropic Messages, эмбеддинги, изображения, видео, распознавание речи, файлы, модерация, каталог моделей с ценами в рублях, баланс, расход ключа и стоимость каждой генерации.

SDK генерируется из OpenAPI-спецификации ZvenoAI, поэтому типы запросов и ответов совпадают с API.

## Установка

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

Нужна Java 11+. Ключ создаётся в [кабинете](https://zveno.ai/api-keys):

```bash
export ZVENOAI_API_KEY="sk-..."
```

## Быстрый старт

```java
import ai.zveno.ZvenoAI;
import ai.zveno.resources.chat.requests.SendChatRequest;
import ai.zveno.types.ChatMessage;
import ai.zveno.types.ChatMessageContent;
import java.util.List;

ZvenoAI client = ZvenoAI.builder().build(); // ключ из ZVENOAI_API_KEY или .apiKey("sk-...")

var completion = client.chat().send(SendChatRequest.builder()
    .model("anthropic/claude-sonnet-4.6")
    .messages(List.of(ChatMessage.builder()
        .role("user")
        .content(ChatMessageContent.of("Привет! Расскажи о себе в двух предложениях."))
        .build()))
    .build());
System.out.println(completion.getChoices().get(0).getMessage().getContent());
```

Модель всегда указывается как `vendor/model`. Список моделей — `client.models().list()` или [каталог на сайте](https://zveno.ai/models).

### Стриминг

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

Цикл, прерванный раньше времени, соединение не закрывает, поэтому поток открывается в `try`: выход из блока закрывает соединение.

Если ошибка случится посреди потока, HTTP-статус уже 200: она придёт последним чанком с `finish_reason: "error"` и полем `chunk.getError()`. Проверяйте его, иначе оборванный ответ выглядит как успешный.

Так же работают `client.responses().sendStream()` и `client.messages().sendStream()` (Anthropic Messages). Асинхронный клиент — `AsyncZvenoAI`, методы возвращают `CompletableFuture`.

## Выбор провайдера

```java
client.chat().send(SendChatRequest.builder()
    .model("anthropic/claude-sonnet-4.6")
    .messages(messages)
    .provider(ProviderPreferences.builder()
        .zdr(true)        // только провайдеры без хранения данных
        .sort("price")    // сначала дешёвые
        .build())
    .models(List.of("openai/gpt-5")) // запасная модель
    .build());
```

Невыполнимое ограничение отклоняет запрос с ошибкой 400, а не подбирает замену молча.

## Стоимость, баланс и расход

```java
var key = client.key().get().getData();
System.out.println(key.getBalance()); // рубли
```

Стоимость конкретной генерации — `client.generations().get(...)` по `id` ответа.

## Другие методы

| Метод | Что делает |
|---|---|
| `client.responses().send()` | Responses API |
| `client.messages().send()`, `sendStream()` | Anthropic Messages API, обычный ответ и поток событий |
| `client.embeddings().generate()` | Эмбеддинги |
| `client.rerank().rerank()` | Переранжирование документов по запросу. Пока недоступно: API отвечает 501 |
| `client.images().generate()`, `generateStream()` | Генерация изображений, обычный ответ и поток с промежуточными картинками |
| `client.videos().create()`, `get()`, `getContent()` | Генерация видео |
| `client.audio().transcribe()` | Распознавание речи |
| `client.files().upload()`, `list()`, `get()`, `getContent()`, `delete()` | Файлы |
| `client.containers().create()`, `list()`, `get()`, `delete()`, `client.containers().files()` | Контейнеры для инструментов: создание, файлы, перенос результата в Files API |
| `client.moderations().create()` | Модерация |

## Ошибки

Ответ 4xx или 5xx бросает свой класс исключения из `ai.zveno.errors`: `BadRequestError`, `UnauthorizedError`, `PaymentRequiredError` (не хватает денег на балансе или в лимите ключа), `TooManyRequestsError` и другие. У всех есть `statusCode()` и `body()`.

## Настройки

`ZvenoAI.builder()` принимает `.timeout(секунды)` (по умолчанию 600), `.maxRetries(n)`, `.url(...)` для своего адреса и `.httpClient(...)` для своего `OkHttpClient`. В каждый метод можно передать `RequestOptions`. Сырой ответ с заголовками — `client.chat().withRawResponse()`.

Повтор создания видео не приводит ко второй оплате: SDK отправляет `videos().create()` с заголовком `Idempotency-Key`, и повтор вернёт первую задачу. Свой ключ можно передать в запросе.

## Известные ограничения

- `rerank` пока недоступен: API отвечает 501. Метод останется в SDK и заработает без обновления, когда его включат.
- `audio().transcribe()` разбирает только JSON-ответ: используйте `response_format` `json` или `verbose_json`.

## Версии

SDK следует [semver](https://semver.org/lang/ru/). Пока версия `0.x`, минорный выпуск может менять публичный интерфейс; изменения описаны в [CHANGELOG](https://github.com/zvenoai/java-sdk/blob/main/CHANGELOG.md).

## Документация и поддержка

- Документация API: https://zveno.ai/docs
- Каталог моделей и цены: https://zveno.ai/models
- Поддержка: support@zveno.ai

## Лицензия

Apache-2.0
