package ai.zveno.scenarios;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ai.zveno.ZvenoAI;
import ai.zveno.errors.NotFoundError;
import ai.zveno.resources.containers.files.requests.ListFilesRequest;
import ai.zveno.resources.containers.files.requests.RoutesContainerFileUploadMultipart;
import ai.zveno.resources.containers.requests.CreateContainerRequest;
import ai.zveno.resources.files.requests.RoutesFileUploadMultipart;
import ai.zveno.resources.files.types.UploadFilesRequestExpiresAfterAnchor;
import ai.zveno.types.Container;
import ai.zveno.types.ContainerFile;
import ai.zveno.types.ContainerFileList;
import ai.zveno.types.OpenAiFile;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okio.Buffer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Файлы и контейнеры: multipart-загрузка, скачивание, перенос результата в Files API. */
class FilesTest {
  private static final String FILE = "{\"id\":\"file_1\",\"object\":\"file\",\"bytes\":5,\"created_at\":1766000000,"
      + "\"filename\":\"a.txt\",\"purpose\":\"user_data\",\"status\":\"processed\"}";
  private static final String CONTAINER = "{\"id\":\"cntr_1\",\"object\":\"container\",\"name\":\"report\",\"created_at\":1,"
      + "\"status\":\"expired\",\"last_active_at\":1,"
      + "\"expires_after\":{\"anchor\":\"last_active_at\",\"minutes\":20}}";
  private static final String CONTAINER_FILE = "{\"id\":\"cfile_1\",\"object\":\"container.file\","
      + "\"container_id\":\"cntr_1\",\"bytes\":5,\"created_at\":1766000000,\"path\":\"/home/a.txt\",\"source\":\"user\"}";

  private MockWebServer server;
  private ZvenoAI client;

  @BeforeEach
  void setUp() throws Exception {
    server = new MockWebServer();
    server.start();
    client = ZvenoAI.builder().apiKey("zv-test").url(server.url("/").toString()).maxRetries(0).build();
  }

  @AfterEach
  void tearDown() throws Exception {
    server.shutdown();
  }

  private static MockResponse json(int status, String body) {
    return new MockResponse().setResponseCode(status).setHeader("Content-Type", "application/json").setBody(body);
  }

  @Test
  void uploadSendsFileAndExpiry(@TempDir Path dir) throws Exception {
    server.enqueue(json(200, FILE));
    File file = Files.writeString(dir.resolve("a.txt"), "hello").toFile();
    Object uploaded = client.files().upload(file, RoutesFileUploadMultipart.builder()
        .expiresAfterAnchor(UploadFilesRequestExpiresAfterAnchor.CREATED_AT)
        .expiresAfterSeconds(3600L)
        .build()).get();
    assertEquals("a.txt", ((OpenAiFile) uploaded).getFilename());

    String body = server.takeRequest().getBody().readUtf8();
    assertTrue(body.contains("name=\"file\"; filename=\"a.txt\""), body);
    assertTrue(body.contains("hello"), body);
    assertTrue(body.contains("name=\"expires_after[anchor]\""), body);
    assertTrue(body.contains("created_at"), body);
    assertTrue(body.contains("name=\"expires_after[seconds]\""), body);
    assertTrue(body.contains("3600"), body);
  }

  @Test
  void downloadsContentByteForByte() throws Exception {
    byte[] data = {0, -1, 10, 13, -128};
    server.enqueue(new MockResponse().setHeader("Content-Type", "image/png").setBody(new Buffer().write(data)));
    try (InputStream content = client.files().getContent("file_1")) {
      assertArrayEquals(data, content.readAllBytes());
    }
    assertEquals("/v1/files/file_1/content", server.takeRequest().getPath());
  }

  @Test
  void containerLifecycle() throws Exception {
    server.enqueue(json(200, CONTAINER));
    server.enqueue(json(200, CONTAINER_FILE));
    server.enqueue(json(200, FILE));

    Container container = client.containers().create(CreateContainerRequest.builder().name("report").build());
    assertEquals("{\"name\":\"report\"}", server.takeRequest().getBody().readUtf8());
    ContainerFile added = client.containers().files().upload(container.getId(), Optional.empty(),
        RoutesContainerFileUploadMultipart.builder().fileId("file_1").build());
    String body = server.takeRequest().getBody().readUtf8();
    assertTrue(body.contains("name=\"file_id\"") && body.contains("file_1"), body);
    assertEquals("file_1", client.containers().files().promote(container.getId(), added.getId()).getId());
    assertEquals("/v1/containers/cntr_1/files/cfile_1/promote", server.takeRequest().getPath());
  }

  @Test
  void pagesContainerFilesAndMapsNotFound() throws Exception {
    server.enqueue(json(200, "{\"object\":\"list\",\"data\":[" + CONTAINER_FILE
        + "],\"has_more\":true,\"first_id\":\"cfile_1\",\"last_id\":\"cfile_1\"}"));
    server.enqueue(json(404, "{\"error\":{\"code\":404,\"message\":\"container not found\"}}"));
    ContainerFileList page = client.containers().files().list("cntr_1",
        ListFilesRequest.builder().limit(1).after("cfile_0").build());
    assertTrue(page.getHasMore());
    assertEquals("/v1/containers/cntr_1/files?limit=1&after=cfile_0", server.takeRequest().getPath());
    assertThrows(NotFoundError.class, () -> client.containers().get("cntr_2"));
  }

  @Test
  void containerReadsAndDeletesReachTheirUrls() throws Exception {
    byte[] data = {0, -1, 10, 13, -128};
    server.enqueue(json(200, "{\"object\":\"list\",\"data\":[" + CONTAINER + "],\"has_more\":false}"));
    server.enqueue(json(200, CONTAINER_FILE));
    server.enqueue(new MockResponse().setHeader("Content-Type", "image/png").setBody(new Buffer().write(data)));
    server.enqueue(json(200, "{\"id\":\"cfile_1\",\"object\":\"container.file.deleted\",\"deleted\":true}"));
    server.enqueue(json(200, "{\"id\":\"cntr_1\",\"object\":\"container.deleted\",\"deleted\":true}"));

    assertEquals("cntr_1", client.containers().list().getData().get(0).getId());
    assertEquals("/home/a.txt", client.containers().files().get("cntr_1", "cfile_1").getPath());
    try (InputStream content = client.containers().files().getContent("cntr_1", "cfile_1")) {
      assertArrayEquals(data, content.readAllBytes());
    }
    client.containers().files().delete("cntr_1", "cfile_1");
    client.containers().delete("cntr_1");

    assertEquals("GET /v1/containers HTTP/1.1", server.takeRequest().getRequestLine());
    assertEquals("GET /v1/containers/cntr_1/files/cfile_1 HTTP/1.1", server.takeRequest().getRequestLine());
    assertEquals("GET /v1/containers/cntr_1/files/cfile_1/content HTTP/1.1", server.takeRequest().getRequestLine());
    assertEquals("DELETE /v1/containers/cntr_1/files/cfile_1 HTTP/1.1", server.takeRequest().getRequestLine());
    assertEquals("DELETE /v1/containers/cntr_1 HTTP/1.1", server.takeRequest().getRequestLine());
  }
}
