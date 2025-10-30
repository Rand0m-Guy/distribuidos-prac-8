import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.util.ArrayList;

public class Cancion {
    String  titulo;
    String videoID;
    String photoURL;

    Cancion(String titulo, String videoID) {
        this.titulo = titulo;
        this.videoID = videoID;
    }

    Cancion(String titulo, String videoID, String photoURL) {
        this.titulo = titulo;
        this.videoID = videoID;
        this.photoURL = photoURL;
    }

    Cancion(JsonObject json) {
        this.titulo = json.get("titulo").getAsString();
        this.videoID = json.get("videoURL").getAsString();
        this.photoURL = json.get("photoURL").getAsString();
    }

    public JsonObject toJSON() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("titulo", this.titulo);
        jsonObject.addProperty("videoID", this.videoID);
        jsonObject.addProperty("photoURL", this.photoURL);
        return jsonObject;
    }
}
