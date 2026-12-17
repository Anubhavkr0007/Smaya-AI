package controller;

import Model.SearchOutcome;
import Model.SearchResult;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import service.SearchService;
import utils.Http;
import utils.JsonUtil;

public class SearchController implements HttpHandler {

    // One service for the whole server so the PDF text cache is reused between searches.
    private final SearchService searchService = new SearchService();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            if (Http.prepare(exchange)) {
                return;
            }

            String keyword = Http.param(exchange, "q");
            if (keyword == null || keyword.isBlank()) {
                Http.sendText(exchange, 400, "Missing search query");
                return;
            }

            SearchOutcome outcome;
            try {
                outcome = searchService.search(keyword.trim());
            } catch (RuntimeException | OutOfMemoryError e) {
                System.err.println("Search failed: " + e);
                Http.sendText(exchange, 500, "Search failed. Please try a different keyword.");
                return;
            }

            StringBuilder json = new StringBuilder("{\"results\":[");
            for (int i = 0; i < outcome.getResults().size(); i++) {
                SearchResult r = outcome.getResults().get(i);
                if (i > 0) {
                    json.append(',');
                }
                json.append("{\"name\":").append(JsonUtil.quote(r.getName()))
                        .append(",\"path\":").append(JsonUtil.quote(r.getPath()))
                        .append(",\"type\":").append(JsonUtil.quote(r.getType()))
                        .append(",\"matchedBy\":").append(JsonUtil.quote(r.getMatchedBy()))
                        .append('}');
            }
            json.append("],\"partial\":").append(outcome.isPartial())
                    .append(",\"tookMs\":").append(outcome.getTookMs()).append('}');

            Http.sendJson(exchange, 200, json.toString());
        } finally {
            exchange.close();
        }
    }
}
