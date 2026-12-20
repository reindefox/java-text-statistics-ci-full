package io.github.sample.textstatistics;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Small HTTP adapter exposing text statistics over a plain-text POST API. */
public final class TextStatisticsHttpServer implements AutoCloseable {
    private static final int MAX_REQUEST_BYTES = 1_048_576;

    private final HttpServer server;
    private final ExecutorService executor;

    private TextStatisticsHttpServer(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        executor = Executors.newFixedThreadPool(4);
        server.setExecutor(executor);
        server.createContext("/", this::handle);
    }

    /** Starts the server on the given port. Pass 0 to use an ephemeral port (tests). */
    public static TextStatisticsHttpServer start(int port) throws IOException {
        TextStatisticsHttpServer result = new TextStatisticsHttpServer(port);
        result.server.start();
        return result;
    }

    /** Returns the actual TCP port, including the ephemeral port chosen by the OS. */
    public int port() {
        return server.getAddress().getPort();
    }

    private void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if ("/health".equals(path)) {
            if (!"GET".equals(method)) {
                send(exchange, 405, "{\"error\":\"method_not_allowed\"}");
                return;
            }
            send(exchange, 200, "{\"status\":\"ok\"}");
            return;
        }

        if ("/api/analyze".equals(path)) {
            if (!"POST".equals(method)) {
                send(exchange, 405, "{\"error\":\"method_not_allowed\"}");
                return;
            }

            byte[] request;
            try (InputStream input = exchange.getRequestBody()) {
                request = input.readNBytes(MAX_REQUEST_BYTES + 1);
            }
            if (request.length > MAX_REQUEST_BYTES) {
                send(exchange, 413, "{\"error\":\"request_too_large\"}");
                return;
            }

            String text = new String(request, StandardCharsets.UTF_8);
            TextStatistics.Result result = TextStatistics.analyze(text);
            String json = "{\"characters\":" + result.characters()
                    + ",\"words\":" + result.words()
                    + ",\"uniqueWords\":" + result.uniqueWords() + "}";
            send(exchange, 200, json);
            return;
        }

        send(exchange, 404, "{\"error\":\"not_found\"}");
    }

    private static void send(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    @Override
    public void close() {
        server.stop(0);
        executor.shutdownNow();
    }
}
