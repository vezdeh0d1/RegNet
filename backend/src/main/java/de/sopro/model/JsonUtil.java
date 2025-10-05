package de.sopro.model;
import com.google.gson.Gson;

public class JsonUtil {
    private static final Gson gson = new Gson();
    //ein java Objekt in eine Json  umwandeln
    public static String toJson(Object obj){
        return gson.toJson(obj);
    }
    //von einer json wieder in ein Java Objekt umwandeln
    public static <T> T fromJson(String json, Class<T> klass){
        return gson.fromJson(json, klass);
    }
    
}
