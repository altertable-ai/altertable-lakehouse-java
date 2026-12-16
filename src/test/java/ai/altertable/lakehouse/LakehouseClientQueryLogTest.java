package ai.altertable.lakehouse;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class LakehouseClientQueryLogTest {
  private static final UUID QUERY_ID = UUID.fromString("03dc0291-ca25-439b-ab3c-4d76b6cd0892");
  private static final String RUNNING = """
      {
        "uuid":"03dc0291-ca25-439b-ab3c-4d76b6cd0892",
        "start_time":"2026-10-21T12:47:00.38332771Z", "end_time":null,
        "duration_ms":null, "query":"SELECT count(*) FROM hits",
        "session_id":"01a15e80-2126-72b1-9293-3ad1199ea0b2",
        "client_interface":"HTTP", "error":null, "stats":null,
        "visible":true, "requested_by":"someone", "user_agent":"ua",
        "threads":32, "fingerprint":9223372036854775807,
        "session_catalog":"catalog", "session_schema":"main",
        "percentage":30.001622776575903, "rows_processed":30000872,
        "total_rows":99997499, "future_field":"ignored"
      }
      """;

  @Test void decodesCurrentHttpQueryLogOverThePublicTransport() throws Exception {
    withResponse(RUNNING, client -> {
      var log = client.getQuery(QUERY_ID);
      assertEquals(QUERY_ID, log.uuid());
      assertEquals("HTTP", log.clientInterface().name());
      assertEquals(30.001622776575903, log.progress().percentage());
      assertEquals(30000872L, log.progress().rowsProcessed());
      assertEquals(99997499L, log.progress().totalRows());
      assertNull(log.durationMs());
      assertEquals(32, log.threads());
      assertEquals(Long.valueOf(Long.MAX_VALUE), log.fingerprint());
      assertEquals("catalog", log.sessionCatalog());
      assertEquals("main", log.sessionSchema());
      assertEquals(30000872L, log.rowsProcessed());
      assertEquals(99997499L, log.totalRows());
      var wire = new ObjectMapper().valueToTree(log);
      assertFalse(wire.has("progress"));
      assertTrue(wire.path("fingerprint").isIntegralNumber());
      assertEquals(Long.MAX_VALUE, wire.path("fingerprint").longValue());
      assertEquals(30000872L, wire.path("rows_processed").asLong());
    });
  }

  @Test void finishedQueriesHaveNoProgressEstimate() throws Exception {
    withResponse("""
        {"uuid":"03dc0291-ca25-439b-ab3c-4d76b6cd0892", "client_interface":"HTTP",
         "duration_ms":42, "end_time":"2026-10-21T12:47:01Z"}
        """, client -> {
      var log = client.getQuery(QUERY_ID);
      assertNull(log.progress());
      assertNull(log.percentage());
      assertNull(log.rowsProcessed());
      assertNull(log.totalRows());
      assertNull(log.threads());
      assertNull(log.fingerprint());
      assertEquals(42L, log.durationMs());
      var wire = new ObjectMapper().valueToTree(log);
      assertFalse(wire.has("fingerprint"));
      assertFalse(wire.has("percentage"));
      assertFalse(wire.has("rows_processed"));
      assertFalse(wire.has("total_rows"));
    });
  }

  @Test void fingerprintRetainsSignedInt64AndExplicitNull() throws Exception {
    withResponse("{\"fingerprint\":-9223372036854775808}", client -> {
      var log = client.getQuery(QUERY_ID);
      assertEquals(Long.valueOf(Long.MIN_VALUE), log.fingerprint());
      var wire = new ObjectMapper().valueToTree(log);
      assertTrue(wire.path("fingerprint").isIntegralNumber());
      assertEquals(Long.MIN_VALUE, wire.path("fingerprint").longValue());
    });
    withResponse("{\"fingerprint\":null}", client ->
        assertNull(client.getQuery(QUERY_ID).fingerprint()));
  }

  @Test void retainsLegacySessionKindAndSourceConstructor() throws Exception {
    withResponse("{\"client_interface\":\"HttpQuery\"}", client ->
        assertEquals(LakehouseClient.SessionKind.HttpQuery, client.getQuery(QUERY_ID).clientInterface()));
    var log = new LakehouseClient.QueryLogResponse(QUERY_ID, null, null, null, "SELECT 1",
        null, LakehouseClient.SessionKind.HTTP, null, null,
        new LakehouseClient.QueryProgress(50.0, 5, 10), true, null, null);
    assertEquals(new LakehouseClient.QueryProgress(50.0, 5, 10), log.progress());
    assertEquals(5L, log.rowsProcessed());
  }

  @Test void sessionlessCancellationSendsNoQueryStringOrBody() throws Exception {
    assertCancellation(false);
  }

  @Test void explicitLegacySessionIdRemainsEncodedOnTheWire() throws Exception {
    assertCancellation(true);
  }

  private static void assertCancellation(boolean legacy) throws Exception {
    AtomicReference<String> request = new AtomicReference<>();
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/query/" + QUERY_ID, exchange -> {
      request.set(exchange.getRequestMethod() + " " + exchange.getRequestURI() + " "
          + exchange.getRequestBody().readAllBytes().length);
      byte[] response = "{\"cancelled\":true,\"message\":\"cancelled\"}".getBytes(StandardCharsets.UTF_8);
      exchange.sendResponseHeaders(200, response.length);
      try (var output = exchange.getResponseBody()) { output.write(response); }
    });
    server.start();
    try {
      var client = client(server);
      var response = legacy ? client.cancelQuery(QUERY_ID, "session &value") : client.cancelQuery(QUERY_ID);
      assertTrue(response.cancelled());
      assertEquals("cancelled", response.message());
      assertEquals("DELETE /query/" + QUERY_ID + (legacy ? "?session_id=session%20%26value" : "") + " 0", request.get());
    } finally { server.stop(0); }
  }

  private static LakehouseClient client(HttpServer server) {
    return new LakehouseClient(new LakehouseClient.Config()
        .baseUrl("http://127.0.0.1:" + server.getAddress().getPort())
        .credentials("test", "test").retries(0));
  }

  @FunctionalInterface
  private interface Assertion { void check(LakehouseClient client) throws Exception; }

  private static void withResponse(String body, Assertion assertion) throws Exception {
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/query/" + QUERY_ID, exchange -> {
      byte[] response = body.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, response.length);
      try (var output = exchange.getResponseBody()) { output.write(response); }
    });
    server.start();
    try {
      assertion.check(client(server));
    } finally { server.stop(0); }
  }
}
