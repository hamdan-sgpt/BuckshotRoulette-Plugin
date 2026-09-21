package com.buckshot.utils;

import com.buckshot.BuckshotRoulette;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;

public class ResourcePackServer {
    private HttpServer server;
    private final BuckshotRoulette plugin;

    public ResourcePackServer(BuckshotRoulette plugin) {
        this.plugin = plugin;
    }

    public void start(String ip, int port) {
        try {
            InetSocketAddress address;
            if (ip == null || ip.isEmpty() || ip.equals("*") || ip.equals("0.0.0.0")) {
                address = new InetSocketAddress(port);
            } else {
                address = new InetSocketAddress(ip, port);
            }

            server = HttpServer.create(address, 0);
            server.createContext("/resourcepack.zip", new HttpHandler() {
                @Override
                public void handle(HttpExchange exchange) throws IOException {
                    File file = new File(plugin.getDataFolder(), "BuckshotRoulette_ResourcePack.zip");
                    if (!file.exists()) {
                        exchange.sendResponseHeaders(404, 0);
                        exchange.close();
                        return;
                    }

                    exchange.getResponseHeaders().set("Content-Type", "application/zip");
                    exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
                    exchange.sendResponseHeaders(200, file.length());

                    try (FileInputStream fis = new FileInputStream(file);
                         OutputStream os = exchange.getResponseBody()) {
                        byte[] buffer = new byte[4096];
                        int bytesRead;
                        while ((bytesRead = fis.read(buffer)) != -1) {
                            os.write(buffer, 0, bytesRead);
                        }
                    }
                    exchange.close();
                }
            });
            server.setExecutor(null); // default executor
            server.start();
            plugin.getLogger().info("§a[ Resource Pack ] Local server started at http://" + (ip == null || ip.isEmpty() || ip.equals("0.0.0.0") ? "localhost" : ip) + ":" + port + "/resourcepack.zip");
        } catch (IOException e) {
            plugin.getLogger().warning("§c[ Resource Pack ] Failed to start local server on port " + port + ": " + e.getMessage());
        }
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
            plugin.getLogger().info("§c[ Resource Pack ] Local server stopped.");
        }
    }
}
