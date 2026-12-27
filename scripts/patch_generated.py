"""Исправления поверх кода генератора; запускает scripts/generate.sh.

Каждая замена обязана найти ровно ожидаемое число мест: если новая версия генератора
поменяла код, генерация падает, и исправление пересматривают, а не теряют молча.
"""
import pathlib
import re
import shutil
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = pathlib.Path(sys.argv[1])
PATCHES = ROOT / "scripts/generated_patches"


def replace(path: str, old: str, new: str, count: int) -> None:
    file = SRC / path
    text = file.read_text()
    found = text.count(old)
    if found != count:
        sys.exit(f"{path}: expected {count} matches, found {found}: {old!r}")
    file.write_text(text.replace(old, new))


# Ключ клиента добавлялся вторым заголовком рядом со сгенерированным, и повтор с тем же
# ключом создавал новое видео.
for name in ("RawVideosClient", "AsyncRawVideosClient"):
    replace(
        f"resources/videos/{name}.java",
        '_requestBuilder.addHeader("Idempotency-Key"',
        '_requestBuilder.header("Idempotency-Key"',
        1,
    )

# Имя заголовка не зависит от регистра: рядом с «idempotency-key» клиента появлялся второй ключ.
replace(
    "core/IdempotencyUtils.java",
    "Map<String, String> result = new HashMap<>(headers);",
    "Map<String, String> result = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);\n        result.putAll(headers);",
    1,
)
replace("core/IdempotencyUtils.java", "import java.util.HashMap;\nimport java.util.Map;\n", "import java.util.Map;\nimport java.util.TreeMap;\n", 1)

# Настройки таймаута по умолчанию у генератора нет, а минуты не хватает на долгую генерацию.
replace("core/ClientOptions.java", "this.timeout.orElse(60)", "this.timeout.orElse(600)", 1)
for name, count in (("core/ClientOptions", 2), ("ZvenoAIBuilder", 1), ("AsyncZvenoAIBuilder", 1)):
    replace(f"{name}.java", "Defaults to 60 seconds.", "Defaults to 600 seconds.", count)

shutil.copy(PATCHES / "ErrorStatusInterceptor.java", SRC / "core/ErrorStatusInterceptor.java")
replace(
    "core/ClientOptions.java",
    "      httpClientBuilder.addInterceptor(new ResponseDecompressionInterceptor());\n",
    "      httpClientBuilder.addInterceptor(new ErrorStatusInterceptor());\n"
    "      httpClientBuilder.addInterceptor(new ResponseDecompressionInterceptor());\n",
    1,
)

# По User-Agent поддержка узнаёт SDK и версию: без него уходит имя библиотеки OkHttp.
options = SRC / "core/ClientOptions.java"
version = re.search(r'"X-Fern-SDK-Version", "([^"]+)"', options.read_text())
if version is None:
    sys.exit("core/ClientOptions.java: SDK version not found")
replace(
    "core/ClientOptions.java",
    "    this.headers = new HashMap<>();\n    this.headers.putAll(headers);\n",
    "    this.headers = new HashMap<>();\n    this.headers.putAll(headers);\n"
    '    if (headers.keySet().stream().noneMatch("User-Agent"::equalsIgnoreCase)) {\n'
    f'      this.headers.put("User-Agent", "zvenoai-java/{version[1]}");\n'
    "    }\n",
    1,
)
