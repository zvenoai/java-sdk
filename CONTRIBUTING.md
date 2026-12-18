# Участие в разработке

Почти весь код в `src/main/java/ai/zveno/` сгенерирован из OpenAPI-спецификации ZvenoAI (`fern/openapi.yml`). Правки сгенерированных файлов перезапишет следующая генерация, поэтому pull request с ними мы не принимаем.

## Сообщить об ошибке

Откройте issue и укажите:

- что делали (минимальный код, модель, параметры запроса);
- что ожидали и что получили, текст ошибки и `body` исключения;
- версии SDK, Java и OkHttp.

Не прикладывайте API-ключи. Вопросы по балансу и счетам — на support@zveno.ai.

## Что можно менять руками

- `src/test/java/ai/zveno/scenarios/` — сценарные тесты на MockWebServer;
- `fern/openapi-overrides.yml`, `fern/generators.yml` — настройки генерации;
- `pom.xml`, `scripts/`, README, CHANGELOG, CI.

```bash
mvn -B verify
```

Перегенерация (нужны Docker и `npm i -g fern-api`): `scripts/generate.sh`.
