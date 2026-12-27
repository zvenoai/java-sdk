package ai.zveno.core;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.deser.DeserializationProblemHandler;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

/** С {@code encoding_format: base64} вектор приходит строкой из float32 (little-endian), а не массивом чисел. */
final class Base64EmbeddingHandler extends DeserializationProblemHandler {
  @Override
  public Object handleUnexpectedToken(DeserializationContext context, JavaType targetType, JsonToken token,
      JsonParser parser, String failureMessage) throws IOException {
    if (token != JsonToken.VALUE_STRING || !targetType.isCollectionLikeType()
        || !targetType.getContentType().hasRawClass(Double.class)) {
      return NOT_HANDLED;
    }
    byte[] bytes;
    try {
      bytes = Base64.getDecoder().decode(parser.getText());
    } catch (IllegalArgumentException e) {
      return NOT_HANDLED;
    }
    if (bytes.length % Float.BYTES != 0) {
      return NOT_HANDLED;
    }
    ByteBuffer buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN);
    List<Double> vector = new ArrayList<>(bytes.length / Float.BYTES);
    while (buffer.hasRemaining()) {
      vector.add((double) buffer.getFloat());
    }
    return vector;
  }
}
