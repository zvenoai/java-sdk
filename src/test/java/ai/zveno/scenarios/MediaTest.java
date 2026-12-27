package ai.zveno.scenarios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.zveno.ZvenoAI;
import ai.zveno.resources.audio.requests.RoutesAudioTranscriptionMultipart;
import ai.zveno.resources.images.requests.GenerateImagesStreamRequest;
import ai.zveno.types.AudioTranscriptionResponse;
import ai.zveno.types.ImageGenerationStreamEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Распознавание речи и генерация картинок. */
class MediaTest {
  private static final Pattern LIST_FIELD = Pattern.compile("name=\"(\\w+\\[\\])\"\r\n(?:.+\r\n)*\r\n([^\r]*)");

  private MockWebServer server;
  private ZvenoAI client;

  @BeforeEach
  void setUp() throws Exception {
    server = new MockWebServer();
    server.start();
    client = ZvenoAI.builder().apiKey("k").url(server.url("/").toString()).maxRetries(0).build();
  }

  @AfterEach
  void tearDown() throws Exception {
    server.shutdown();
  }

  @Test
  void transcriptionListsUseNamesTheApiReads(@TempDir Path dir) throws Exception {
    server.enqueue(new MockResponse().setHeader("Content-Type", "application/json")
        .setBody("{\"text\":\"привет\",\"usage\":{\"type\":\"duration\",\"seconds\":2.5}}"));
    File speech = Files.writeString(dir.resolve("a.wav"), "RIFF").toFile();
    AudioTranscriptionResponse out = client.audio().transcribe(speech, RoutesAudioTranscriptionMultipart.builder()
        .model("openai/whisper-1")
        .timestampGranularitiesArray(List.of("word", "segment"))
        .knownSpeakerNamesArray(List.of("Анна", "Борис"))
        .build());

    assertEquals(2.5, out.getUsage().get().getSeconds().get());
    List<String> fields = LIST_FIELD.matcher(server.takeRequest().getBody().readUtf8()).results()
        .map((MatchResult m) -> m.group(1) + "=" + m.group(2)).collect(Collectors.toList());
    assertEquals(List.of("timestamp_granularities[]=word", "timestamp_granularities[]=segment",
        "known_speaker_names[]=Анна", "known_speaker_names[]=Борис"), fields);
  }

  @Test
  void imageStreamYieldsPartialFinishedAndError() throws Exception {
    server.enqueue(new MockResponse().setHeader("Content-Type", "text/event-stream").setBody(
        "event: image_generation.partial_image\ndata: {\"partial_image_index\":0,\"b64_json\":\"QQ==\"}\n\n"
            + "event: image_generation.completed\ndata: {\"b64_json\":\"QUI=\",\"created\":1766000000}\n\n"
            + "event: image_generation.error\ndata: {\"message\":\"provider error\"}\n\n"
            + "data: [DONE]\n\n"));
    List<ImageGenerationStreamEvent> events = new ArrayList<>();
    client.images().generateStream(GenerateImagesStreamRequest.builder().model("openai/gpt-image-1").prompt("кот").build())
        .forEach(events::add);

    assertEquals(3, events.size());
    assertEquals(0, events.get(0).getPartialImageIndex().get());
    assertEquals("QUI=", events.get(1).getB64Json().get());
    assertEquals("provider error", events.get(2).getMessage().get());
    assertTrue(server.takeRequest().getBody().readUtf8().contains("\"stream\":true"));
  }
}
