package com.SheriffAnya.LGBTDragoons;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.concurrent.Executors;

/** Минимальный HTTP-сервер, раздающий один файл (resourcepack.zip) игрокам. */
class ResourcePackServer {

    private final LGBTDragoonsPlugin plugin;
    private final File file;
    private final int port;
    private HttpServer server;

    ResourcePackServer(LGBTDragoonsPlugin plugin, File file, int port) {
        this.plugin = plugin;
        this.file = file;
        this.port = port;
    }

    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/resourcepack.zip", this::handle);
        server.setExecutor(Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "LGBTDragoons-ResourcePackServer");
            t.setDaemon(true);
            return t;
        }));
        server.start();
    }

    private void handle(HttpExchange exchange) throws IOException {
        try {
            byte[] data = Files.readAllBytes(file.toPath());
            exchange.getResponseHeaders().set("Content-Type", "application/zip");
            exchange.sendResponseHeaders(200, data.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(data);
            }
        } finally {
            exchange.close();
        }
    }

    void stop() {
        if (server != null) {
            server.stop(0);
        }
    }
}
