#!/usr/bin/env bash
# Перегенерирует SDK из OpenAPI-спеки ZvenoAI.
#   scripts/generate.sh [path/to/full/openapi.yaml]
# С аргументом сначала обновляет fern/openapi.yml из полной спеки api (только /v1).
# Нужны Docker и fern CLI (npm i -g fern-api), версия берётся из pom.xml.
set -euo pipefail
cd "$(dirname "$0")/.."
if [ $# -ge 1 ]; then python3 -I scripts/extract_spec.py "$1" fern/openapi.yml; fi
version=$(sed -n 's:.*<version>\(.*\)</version>.*:\1:p' pom.xml | head -1)
rm -rf build/java
fern generate --local --group java --force --version "$version"
# Генератор кладёт пакет ai.zveno в корень src/main/java; раскладываем по каталогам пакета.
# Сгенерированные тесты лежат в пакете ai.zveno.core, ручные сценарии — в ai.zveno.scenarios.
rm -rf src/main/java/ai/zveno src/test/java/ai/zveno/core
mkdir -p src/main/java/ai/zveno src/test/java/ai/zveno
mv build/java/src/main/java/* src/main/java/ai/zveno/
python3 -I scripts/patch_generated.py src/main/java/ai/zveno
mv build/java/src/test/java/* src/test/java/ai/zveno/ 2>/dev/null || true
mv build/java/reference.md REFERENCE.md
rm -rf build
