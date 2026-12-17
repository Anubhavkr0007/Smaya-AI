package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.awt.Desktop;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import service.SearchService;
import utils.Http;

public class OpenFileController implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            if (Http.prepare(exchange)) {
                return;
            }

            String pathValue = Http.param(exchange, "path");
            if (pathValue == null || pathValue.isBlank()) {
                Http.sendText(exchange, 400, "A file path is required");
                return;
            }

            Path file;
            Path root = SearchService.searchRoot();
            try {
                file = Path.of(pathValue).toRealPath();
            } catch (IOException | RuntimeException e) {
                Http.sendText(exchange, 404, "File not found");
                return;
            }

            // Only files inside the search folder may be opened.
            if (!file.startsWith(root)) {
                Http.sendText(exchange, 403, "File is outside the allowed folder");
                return;
            }
            if (!Files.isRegularFile(file)) {
                Http.sendText(exchange, 400, "Path is not a file");
                return;
            }

            if (open(file)) {
                Http.sendText(exchange, 200, "Opened");
            } else {
                Http.sendText(exchange, 500, "Unable to open file on this system");
            }
        } finally {
            exchange.close();
        }
    }

    private boolean open(Path file) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file.toFile());
                return true;
            }
        } catch (IOException | RuntimeException e) {
            // fall through to the OS command below
        }

        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String path = file.toString();
        try {
            ProcessBuilder builder;
            if (os.contains("win")) {
                builder = new ProcessBuilder("explorer.exe", path);
            } else if (os.contains("mac")) {
                builder = new ProcessBuilder("open", path);
            } else {
                builder = new ProcessBuilder("xdg-open", path);
            }
            builder.start();
            return true;
        } catch (IOException | RuntimeException e) {
            return false;
        }
    }
}
