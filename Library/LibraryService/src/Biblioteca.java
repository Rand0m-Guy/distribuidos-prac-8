import com.google.gson.*;

import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.Semaphore;

public class Biblioteca {
    HashMap<String, Cancion> listaBiblioteca = new HashMap<>();
    private static final Semaphore cambiarBiblioteca = new Semaphore(1);
    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    Biblioteca(JsonArray jsonArray, String pathBiblioteca) throws IOException {
        for(JsonElement jsonElement : jsonArray) {
            String title = jsonElement.getAsJsonObject().get("titulo").getAsString();
            String videoID = jsonElement.getAsJsonObject().get("videoID").getAsString();
            String photoURL = jsonElement.getAsJsonObject().get("photoURL").getAsString();
            if(photoURL.isEmpty()) {
                AnadirCancion(new Cancion(title, videoID));
                continue;
            }
            AnadirCancion(new Cancion(title, videoID, photoURL));
        }
    }

    void cambiarJson(Cancion c, String jsonPath) throws IOException {
        try {
            cambiarBiblioteca.acquire();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        FileReader fr = new FileReader(jsonPath);
        JsonArray biblio = JsonParser.parseReader(fr).getAsJsonArray();
        fr.close();
        biblio.add(c.toJSON());
        FileWriter fw = new FileWriter(jsonPath);
        gson.toJson(biblio, fw);
        fw.flush();
        fw.close();
        cambiarBiblioteca.release();
    }

    void AnadirCancion(Cancion c) throws IOException {
        listaBiblioteca.put(c.titulo, c);
    }

    Cancion GetCancion(String titulo) {
        return listaBiblioteca.get(titulo);
    }

    ArrayList<String> GetTitulos() {
        ArrayList<String> titulos = new ArrayList<>();
        for (String key : listaBiblioteca.keySet()) titulos.add(key);
        return titulos;
    }

    ArrayList<ArrayList<String>> GetTitulosWithID() {
        ArrayList<ArrayList<String>> titulos = new ArrayList<>();
        for (Cancion c : listaBiblioteca.values()) {
            ArrayList<String> temp = new ArrayList<>();
            temp.add(c.titulo);
            temp.add(c.videoID);
            temp.add(c.photoURL);
            titulos.add(temp);
        }

        return titulos;
    }
}
