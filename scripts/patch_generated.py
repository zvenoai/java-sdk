"""Исправления поверх кода генератора; запускает scripts/generate.sh.

Каждая замена обязана найти ровно ожидаемое число мест: если новая версия генератора
поменяла код, генерация падает, и исправление пересматривают, а не теряют молча.
"""
import pathlib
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

shutil.copy(PATCHES / "ErrorStatusInterceptor.java", SRC / "core/ErrorStatusInterceptor.java")
replace(
    "core/ClientOptions.java",
    "      httpClientBuilder.addInterceptor(new ResponseDecompressionInterceptor());\n",
    "      httpClientBuilder.addInterceptor(new ErrorStatusInterceptor());\n"
    "      httpClientBuilder.addInterceptor(new ResponseDecompressionInterceptor());\n",
    1,
)
