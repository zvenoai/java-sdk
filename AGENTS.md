# AGENTS.md

Инструкции для агентов (Claude Code, Codex) в репозитории ZvenoAI SDK для Java.

## Что это

Публичный SDK ZvenoAI, сгенерированный [Fern](https://buildwithfern.com) из OpenAPI-спецификации, тем же генератором и с теми же настройками, что SDK для Python и TypeScript. Один клиент `ZvenoAI` / `AsyncZvenoAI`, группы методов по ресурсам (`chat()`, `responses()`, `models()`, `key()`, ...), типы на каждый запрос и ответ. Координаты Maven: `ai.zveno:zvenoai`.

## Генерированный и ручной код

- `src/main/java/ai/zveno/**` и `src/test/java/ai/zveno/core/**` — сгенерированы. Не редактировать руками: правка теряется при следующей генерации. Ошибку в типах чинить в спеке API (репозиторий контракта ZvenoAI) или временно в `fern/openapi-overrides.yml`.
- `fern/openapi.yml` — публичная часть спеки API, только методы `/v1`. Обновляется `scripts/extract_spec.py` из полной спеки. `fern/openapi-overrides.yml` держать одинаковым с python-sdk и typescript-sdk.
- `scripts/patch_generated.py` и `scripts/generated_patches/` — исправления самого генератора, накладываются после генерации. Если замена не нашла своё место, генерация падает: проверь, исправлен ли дефект в новой версии генератора.
- Руками: `src/test/java/ai/zveno/scenarios/`, `pom.xml`, `scripts/`, README, CHANGELOG, `.github/`.

## Правила

- Репозиторий публичный. Не упоминать внутренние сервисы, поставщиков моделей за API, ключи, адреса и данные клиентов.
- Каждая правка поведения (overrides, настройки генератора) — со сценарным тестом в `src/test/java/ai/zveno/scenarios/` на MockWebServer. Живые запросы к API в тестах запрещены.
- README на русском и английском меняются вместе.

## Команды

```bash
mvn -B verify
scripts/generate.sh [path/to/full/openapi.yaml]   # Docker + fern CLI
```

## Версии

semver. Версия в `pom.xml`. Тег `vX.Y.Z` на коммит из `main` публикует артефакт в Maven Central через CI.
