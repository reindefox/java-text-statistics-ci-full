package io.github.sample.textstatistics;

import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextStatisticsHttpServerTest {
    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void healthEndpointReturnsHealthyStatus() throws Exception {
        try (TextStatisticsHttpServer server = TextStatisticsHttpServer.start(0)) {
            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder(uri(server, "/health")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertEquals("{\"status\":\"ok\"}", response.body());
        }
    }

    @Test
    void analyzeEndpointReturnsUsefulTextStatistics() throws Exception {
        try (TextStatisticsHttpServer server = TextStatisticsHttpServer.start(0)) {
            HttpRequest request = HttpRequest.newBuilder(uri(server, "/api/analyze"))
                    .header("Content-Type", "text/plain; charset=utf-8")
                    .POST(HttpRequest.BodyPublishers.ofString("Hello, world! Hello Java."))
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            assertEquals(200, response.statusCode());
            assertEquals("{\"characters\":25,\"words\":4,\"uniqueWords\":3}", response.body());
        }
    }

    @Test
    void analyzeEndpointRejectsGetRequests() throws Exception {
        try (TextStatisticsHttpServer server = TextStatisticsHttpServer.start(0)) {
            HttpResponse<String> response = client.send(
                    HttpRequest.newBuilder(uri(server, "/api/analyze")).GET().build(),
                    HttpResponse.BodyHandlers.ofString());

            assertEquals(405, response.statusCode());
            assertTrue(response.body().contains("method_not_allowed"));
        }
    }

    private static URI uri(TextStatisticsHttpServer server, String path) {
        return URI.create("http://127.0.0.1:" + server.port() + path);
    }
}
