package server;

import com.sun.net.httpserver.HttpServer;
import controller.OpenFileController;
import controller.SearchController;
import java.net.BindException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;
import service.SearchService;
import utils.Http;

public class Main {

    public static void main(String[] args) throws Exception {
        // Needed so "Open File" works even when Java thinks it is headless.
        System.setProperty("java.awt.headless", "false");

        int port = 8080;
        String configured = System.getenv("SMAYA_PORT");
        if (args.length > 0) {
            configured = args[0];
        }
        if (configured != null && !configured.isBlank()) {
            try {
                port = Integer.parseInt(configured.trim());
            } catch (NumberFormatException e) {
                System.err.println("Invalid port '" + configured + "', using 8080.");
            }
        }

        HttpServer server;
        try {
            // Loopback only: nobody else on your Wi-Fi/network can reach this server.
            server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
        } catch (BindException e) {
            System.err.println("Port " + port + " is already in use.");
            System.err.println("Close the other SMAYA backend window, or run with a different port:");
            System.err.println("    set SMAYA_PORT=8081   (and set the same port in frontend/vite.config.js)");
            System.exit(1);
            return;
        }

        server.createContext("/", exchange -> {
            try {
                Http.sendText(exchange, 200, "SMAYA AI Backend Running");
            } finally {
                exchange.close();
            }
        });
        server.createContext("/api/search", new SearchController());
        server.createContext("/api/open", new OpenFileController());

        // Several threads so a slow search never blocks other requests.
        server.setExecutor(Executors.newFixedThreadPool(6));
        server.start();

        System.out.println("SMAYA backend running at http://127.0.0.1:" + port);
        System.out.println("Searching in: " + SearchService.searchRoot());
    }
}
