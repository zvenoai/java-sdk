package ai.zveno.core;

import ai.zveno.errors.BadGatewayError;
import ai.zveno.errors.BadRequestError;
import ai.zveno.errors.ConflictError;
import ai.zveno.errors.ContentTooLargeError;
import ai.zveno.errors.ForbiddenError;
import ai.zveno.errors.InternalServerError;
import ai.zveno.errors.NotFoundError;
import ai.zveno.errors.PaymentRequiredError;
import ai.zveno.errors.RangeNotSatisfiableError;
import ai.zveno.errors.RequestTimeoutError;
import ai.zveno.errors.ServiceUnavailableError;
import ai.zveno.errors.TooManyRequestsError;
import ai.zveno.errors.UnauthorizedError;
import ai.zveno.types.ErrorResponse;
import java.util.Map;
import okhttp3.Response;

/** Picks the exception class by the HTTP status, whichever statuses the method declares. */
public final class ApiErrors {
  private ApiErrors() {
  }

  public static ZvenoAIApiException forStatus(Object body, Response response) {
    switch (response.code()) {
      case 400: return new BadRequestError(body, response);
      case 401: return new UnauthorizedError(body, response);
      case 403: return new ForbiddenError(body, response);
      case 404: return new NotFoundError(body, response);
      case 413: return new ContentTooLargeError(body, response);
      case 429: return new TooManyRequestsError(body, response);
      case 502: return new BadGatewayError(body, response);
      case 503: return new ServiceUnavailableError(body, response);
      default:
    }
    if (body instanceof Map) {
      try {
        ErrorResponse error = ObjectMappers.JSON_MAPPER.convertValue(body, ErrorResponse.class);
        switch (response.code()) {
          case 402: return new PaymentRequiredError(error, response);
          case 408: return new RequestTimeoutError(error, response);
          case 409: return new ConflictError(error, response);
          case 416: return new RangeNotSatisfiableError(error, response);
          case 500: return new InternalServerError(error, response);
          default:
        }
      } catch (IllegalArgumentException ignored) {
        // Тело не в формате ошибок API: остаётся общее исключение с кодом ответа.
      }
    }
    return new ZvenoAIApiException("Error with status code " + response.code(), response.code(), body, response);
  }
}
