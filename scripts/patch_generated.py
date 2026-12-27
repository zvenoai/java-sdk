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
    "      values.putAll(requestOptions.getHeaders());\n    }\n",
    "      values.putAll(requestOptions.getHeaders());\n    }\n"
    '    if (values.keySet().stream().noneMatch("User-Agent"::equalsIgnoreCase)) {\n'
    f'      values.put("User-Agent", "zvenoai-java/{version[1]}");\n'
    "    }\n",
    1,
)

# null в обязательном поле ронял разбор ответа, за который уже заплачено; пропущенное
# поле при этом проходило. Обращаемся с null так же, как с пропуском.
replace(
    "core/ObjectMappers.java",
    "    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)\n",
    "    .setDefaultSetterInfo(JsonSetter.Value.forValueNulls(Nulls.SKIP))\n"
    "    .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)\n",
    1,
)
replace(
    "core/ObjectMappers.java",
    "import com.fasterxml.jackson.databind.DeserializationFeature;\n",
    "import com.fasterxml.jackson.annotation.JsonSetter;\nimport com.fasterxml.jackson.annotation.Nulls;\n"
    "import com.fasterxml.jackson.databind.DeserializationFeature;\n",
    1,
)

# Scanner прячет ошибку чтения, и ответ, оборванный на середине, выглядел законченным.
replace(
    "core/Stream.java",
    "\n                if (eventDataBuffer.length() > 0) {\n",
    "\n                if (sseScanner.ioException() != null && !isStreamClosed()) {\n"
    "                    throw new ZvenoAIException(\"Stream interrupted before the end of the response\", sseScanner.ioException());\n"
    "                }\n\n"
    "                if (eventDataBuffer.length() > 0) {\n",
    1,
)
replace(
    "core/Stream.java",
    "\n                if (eventDataBuffer.length() > 0 || currentEventType != null) {\n",
    "\n                if (sseScanner.ioException() != null && !isStreamClosed()) {\n"
    "                    throw new ZvenoAIException(\"Stream interrupted before the end of the response\", sseScanner.ioException());\n"
    "                }\n\n"
    "                if (eventDataBuffer.length() > 0 || currentEventType != null) {\n",
    1,
)
replace(
    "core/Stream.java",
    "            } catch (Exception e) {\n                System.err.println(\"Failed to parse SSE stream: \"",
    "            } catch (ZvenoAIException e) {\n                endOfStream = true;\n                throw e;\n"
    "            } catch (Exception e) {\n                System.err.println(\"Failed to parse SSE stream: \"",
    2,
)

# Ответ с векторами в base64 оплачен, но не разбирался: тип поля — список чисел.
shutil.copy(PATCHES / "Base64EmbeddingHandler.java", SRC / "core/Base64EmbeddingHandler.java")
replace(
    "core/ObjectMappers.java",
    "    .setDefaultSetterInfo(",
    "    .addHandler(new Base64EmbeddingHandler())\n    .setDefaultSetterInfo(",
    1,
)

# Стрим отдавался как Iterable без close(): после break закрыть соединение было нечем.
# Конкретный тип остаётся Iterable и работает в try-with-resources.
typed = 0
for file in sorted((SRC / "resources").rglob("*Client.java")):
    text, found = re.subn(r"\bIterable<", "Stream<", file.read_text())
    if not found:
        continue
    text = text.replace("import java.lang.Iterable;\n", "")
    if "import ai.zveno.core.Stream;\n" not in text:
        text = re.sub(r"^import ", "import ai.zveno.core.Stream;\nimport ", text, count=1, flags=re.M)
    file.write_text(text)
    typed += found
if typed == 0:
    sys.exit("streaming methods: Iterable not found")

# Сообщение разбора цитирует событие: ответ модели не должен попадать в stderr приложения.
stream = SRC / "core/Stream.java"
text, hidden = re.subn(
    r'(System\.err\.println\("Failed to parse [^"]*" \+ )(\w+)\.getMessage\(\)', r"\1\2.getClass().getSimpleName()", stream.read_text()
)
if hidden != 6:
    sys.exit(f"stream parse errors: expected 6 matches, found {hidden}")
stream.write_text(text)

# Класс исключения зависел от списка ошибок метода и от формата тела: неверный ключ в credits()
# и страница 502 от прокси давали общее исключение вместо UnauthorizedError и BadGatewayError.
shutil.copy(PATCHES / "ApiErrors.java", SRC / "core/ApiErrors.java")
mapped = 0
for file in sorted((SRC / "resources").rglob("*Client.java")):
    text, found = re.subn(
        r'new ZvenoAIApiException\("Error with status code " \+ response\.code\(\), response\.code\(\), errorBody, response\)',
        "ApiErrors.forStatus(errorBody, response)",
        file.read_text(),
    )
    if not found:
        continue
    text = text.replace("import ai.zveno.core.ZvenoAIApiException;\n", "")
    file.write_text(re.sub(r"^import ", "import ai.zveno.core.ApiErrors;\nimport ", text, count=1, flags=re.M))
    mapped += found
if mapped == 0:
    sys.exit("API exceptions: nothing to change")
