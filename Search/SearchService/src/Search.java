import com.google.gson.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.FileReader;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public class Search {
    private static final String jsonFile = "src/APIKeys.json";

    public static void main(String[] args) throws IOException, InterruptedException {
        HttpServer server = HttpServer.create(new InetSocketAddress(1235), 0);
        server.createContext("/search", new SearchHandler());

        // Start the server
        server.setExecutor(null); // creates a default thread pool
        server.start();
    }

    static class SearchHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            System.out.println("Get a song");
            String metodo = exchange.getRequestMethod();
            String response = "";
            if (metodo.equalsIgnoreCase("GET")) {
                String query = exchange.getRequestURI().getQuery();
                String[] querySep = query.split("=");
                if(querySep.length != 2) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }
                if(!querySep[0].equalsIgnoreCase("title")) {
                    exchange.sendResponseHeaders(400, -1);
                    return;
                }
                query = querySep[1];
                // Connect to Youtube Data API
                String direccionDestino = "https://www.googleapis.com/youtube/v3/search";

                String key = getKey("YoutubeData");

                HttpClient cliente = HttpClient.newHttpClient();
                query = URLEncoder.encode(query, StandardCharsets.UTF_8); // Sanitize for URL
                key = URLEncoder.encode(key, StandardCharsets.UTF_8);
                String parameters = "?part=snippet&maxResults=1&q=" + query + "&type=video&videoEmbeddable=true&key=" + key;

                HttpRequest request;
                    request = HttpRequest.newBuilder()
                            .uri(URI.create(direccionDestino + parameters))
                            .GET()
                            .build();
                try {
                    // Mandar request y obtener respuesta
                    HttpResponse<String> APIResponse = cliente.send(request, HttpResponse.BodyHandlers.ofString());
                    JsonObject respuestaYoutube = JsonParser.parseString(APIResponse.body()).getAsJsonObject();
                    // Parsear respuesta
                    if(respuestaYoutube.get("pageInfo").getAsJsonObject().get("totalResults").getAsInt() < 0) {
                        exchange.sendResponseHeaders(404, -1);
                        return;
                    }

                    String title = respuestaYoutube.get("items").getAsJsonArray().get(0).getAsJsonObject().get("snippet").getAsJsonObject().get("title").getAsString();
                    String videoID = respuestaYoutube.get("items").getAsJsonArray().get(0).getAsJsonObject().get("id").getAsJsonObject().get("videoId").getAsString();
                    String photoURL = respuestaYoutube.get("items").getAsJsonArray().get(0).getAsJsonObject().get("snippet").getAsJsonObject().get("thumbnails").getAsJsonObject().get("high").getAsJsonObject().get("url").getAsString();

                    title = URLEncoder.encode(title, StandardCharsets.UTF_8);
                    videoID = URLEncoder.encode(videoID, StandardCharsets.UTF_8);
                    photoURL = URLEncoder.encode(photoURL, StandardCharsets.UTF_8);

                    // Contestar a cliente
                    response = "{\"title\":\"" + title + "\", \"videoID\":\"" + videoID + "\", \"photoURL\":\"" + photoURL + "\"}";
                    exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "https://practica.loca.lt");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET");
                    exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");
                    exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);

                    try (OutputStream os = exchange.getResponseBody()) {
                        os.write(response.getBytes(StandardCharsets.UTF_8));
                    }
                } catch (InterruptedException | IOException e) {
                    throw new RuntimeException(e);
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }

    private static String getKey(String key) {
        FileReader fr = null;
        try {
            fr = new FileReader(jsonFile);
            JsonElement apiKeys = JsonParser.parseReader(fr).getAsJsonObject().get(key);
            fr.close();
            return apiKeys.getAsJsonObject().get("key").getAsString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}