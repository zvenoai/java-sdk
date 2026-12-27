package ai.zveno.core;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.OptionalInt;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Response;
import okhttp3.ResponseBody;
import okio.BufferedSource;
import okio.ByteString;

/**
 * Долгий нестриминговый запрос API удерживает пробелами: через несколько секунд ожидания уходит
 * HTTP 200, и отказ после этого приходит телом ошибки с кодом внутри. Возвращаем ответу этот код,
 * чтобы он прошёл обычный путь ошибок и повторов, а не выглядел успешным.
 */
public final class ErrorStatusInterceptor implements Interceptor {
  private static final ByteString ERROR = ByteString.encodeUtf8("{\"error\"");
  private static final ByteString TYPE = ByteString.encodeUtf8("{\"type\"");

  private static final Map<String, Integer> ANTHROPIC_STATUS = Map.of(
      "invalid_request_error", 400,
      "authentication_error", 401,
      "billing_error", 402,
      "permission_error", 403,
      "not_found_error", 404,
      "request_too_large", 413,
      "rate_limit_error", 429,
      "api_error", 500,
      "timeout_error", 504,
      "overloaded_error", 529);

  @Override
  public Response intercept(Chain chain) throws IOException {
    Response response = chain.proceed(chain.request());
    ResponseBody body = response.body();
    if (response.code() != 200 || body == null || !isJson(body.contentType()) || !startsAsError(body.source())) {
      return response;
    }
    MediaType contentType = body.contentType();
    byte[] bytes = body.bytes();
    Response.Builder restored = response.newBuilder().body(ResponseBody.create(bytes, contentType));
    OptionalInt status = errorStatus(bytes);
    if (status.isPresent()) {
      restored.code(status.getAsInt());
    }
    return restored.build();
  }

  private static boolean isJson(MediaType type) {
    return type != null && type.subtype().equals("json");
  }

  /** Смотрит начало тела, не вычитывая его: успешный ответ дальше читается потоком. */
  private static boolean startsAsError(BufferedSource source) throws IOException {
    long offset = 0;
    while (source.request(offset + 1) && Character.isWhitespace(source.getBuffer().getByte(offset))) {
      offset++;
    }
    return source.rangeEquals(offset, ERROR) || source.rangeEquals(offset, TYPE);
  }

  private static OptionalInt errorStatus(byte[] bytes) {
    JsonNode body;
    try {
      body = ObjectMappers.JSON_MAPPER.readTree(new String(bytes, StandardCharsets.UTF_8));
    } catch (JsonProcessingException e) {
      return OptionalInt.empty(); // Битый JSON опишет основной путь разбора.
    }
    JsonNode error = body.path("error");
    if (!error.isObject()) {
      return OptionalInt.empty();
    }
    if (body.path("type").asText().equals("error")) {
      return OptionalInt.of(ANTHROPIC_STATUS.getOrDefault(error.path("type").asText(), 500));
    }
    // У неуспешного ответа Responses код ошибки строковый: это результат, а не отказ запроса.
    JsonNode code = error.path("code");
    return code.isInt() && code.asInt() >= 400 && code.asInt() <= 599
        ? OptionalInt.of(code.asInt())
        : OptionalInt.empty();
  }
}
