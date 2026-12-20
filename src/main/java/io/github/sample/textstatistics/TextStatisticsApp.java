package io.github.sample.textstatistics;

import java.io.IOException;

/** CLI entry point; with no arguments the application starts its HTTP API. */
public final class TextStatisticsApp {
    private static final int DEFAULT_PORT = 8080;

    private TextStatisticsApp() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length > 0) {
            runCli(args);
            return;
        }

        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "" + DEFAULT_PORT));
        if (port < 1 || port > 65_535) {
            throw new IllegalArgumentException("PORT must be between 1 and 65535");
        }

        TextStatisticsHttpServer.start(port);
        System.out.println("Text Statistics API listening on port " + port);
    }

    private static void runCli(String[] args) {
        String text = String.join(" ", args);
        TextStatistics.Result result = TextStatistics.analyze(text);

        System.out.println("Characters: " + result.characters());
        System.out.println("Words: " + result.words());
        System.out.println("Unique words: " + result.uniqueWords());
    }
}
