import com.google.gson.*;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.FileReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class Servidor {
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private static final String bibliotecaJson = "src/Biblioteca.json";
    private static Biblioteca biblioteca;

    public static void main(String[] args) throws IOException, InterruptedException {
        FileReader fr = new FileReader(bibliotecaJson);
        JsonArray songs = JsonParser.parseReader(fr).getAsJsonArray();
        biblioteca = new Biblioteca(songs, bibliotecaJson);

        HttpServer server = HttpServer.create(new InetSocketAddress(1234), 0);
        server.createContext("/library", new LibraryHandler());

        // Start the server
        server.setExecutor(null); // creates a default thread pool
        server.start();
    }

    static class LibraryHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String metodo = exchange.getRequestMethod();
            String response = "";

            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "https://practica.loca.lt");
            exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
            exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type");

            if("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            if (metodo.equalsIgnoreCase("GET")) { // Obtener biblioteca
                System.out.println("Ask for library");
                ArrayList<ArrayList<String>> titles = biblioteca.GetTitulosWithID();
                JsonArray jsonArray = new JsonArray();
                for (ArrayList<String> title : titles) {
                    jsonArray.add(gson.toJsonTree(title));
                }
                response = jsonArray.toString();

                exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
                exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);

                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                }
            } else if (metodo.equalsIgnoreCase("POST")) {
                System.out.println("Pone canción");
                String contenido = exchange.getRequestHeaders().getFirst("Content-Type");

                if(!contenido.equalsIgnoreCase("application/json")) {
                    exchange.sendResponseHeaders(405, -1);
                    return;
                }

                InputStream is = exchange.getRequestBody();
                String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                JsonObject jsonObj = gson.fromJson(body, JsonObject.class);
                try {
                    Cancion c = new Cancion(jsonObj);
                    biblioteca.AnadirCancion(c);
                    biblioteca.cambiarJson(c, bibliotecaJson);
                } catch (IOException e) {
                    exchange.sendResponseHeaders(403, -1);
                    throw new RuntimeException(e);
                }

                response = "Y";

                exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
                exchange.sendResponseHeaders(200, response.getBytes(StandardCharsets.UTF_8).length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
            }
        }
    }
}
