package dev.headswap.profile;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

/** Peticiones HTTP (siempre en hilos auxiliares): descarga de PNG y nick -> UUID. */
public final class SkinWeb {
    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) HeadSwap/1.0";

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private SkinWeb() {}

    public static byte[] getBytes(String url) throws IOException {
        HttpResponse<byte[]> res = send(url, "image/png,image/*;q=0.8,*/*;q=0.5");
        if (res.statusCode() != 200) {
            throw new IOException("HTTP " + res.statusCode() + " al pedir " + url);
        }
        byte[] body = res.body();
        if (body.length > MAX_BYTES) throw new IOException("Archivo demasiado grande");
        return body;
    }

    /** Nick premium -> UUID usando la API oficial de Mojang. */
    public static UUID lookupUuid(String name) throws IOException {
        String[] endpoints = {
                "https://api.minecraftservices.com/minecraft/profile/lookup/name/" + name,
                "https://api.mojang.com/users/profiles/minecraft/" + name
        };
        IOException last = null;
        for (String endpoint : endpoints) {
            try {
                HttpResponse<byte[]> res = send(endpoint, "application/json");
                if (res.statusCode() == 404 || res.statusCode() == 204) {
                    throw new IOException("El nick '" + name + "' no existe (no es premium)");
                }
                if (res.statusCode() != 200) {
                    last = new IOException("HTTP " + res.statusCode() + " consultando el nick");
                    continue;
                }
                JsonObject json = JsonParser.parseString(new String(res.body(), java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
                UUID id = HeadSource.tryParseUuid(json.get("id").getAsString());
                if (id != null) return id;
                last = new IOException("Respuesta inesperada de Mojang");
            } catch (IOException e) {
                if (e.getMessage() != null && e.getMessage().contains("no existe")) throw e;
                last = e;
            } catch (RuntimeException e) {
                last = new IOException("Respuesta inesperada de Mojang", e);
            }
        }
        throw last != null ? last : new IOException("No se pudo resolver el nick");
    }

    private static HttpResponse<byte[]> send(String url, String accept) throws IOException {
        URI uri;
        try {
            uri = URI.create(url);
        } catch (IllegalArgumentException e) {
            throw new IOException("URL invalida: " + url);
        }
        String scheme = uri.getScheme();
        if (scheme == null || !(scheme.equals("http") || scheme.equals("https"))) {
            throw new IOException("Solo se permiten URLs http/https");
        }
        HttpRequest req = HttpRequest.newBuilder(uri)
                .timeout(Duration.ofSeconds(15))
                .header("User-Agent", USER_AGENT)
                .header("Accept", accept)
                .GET().build();
        try {
            return HTTP.send(req, HttpResponse.BodyHandlers.ofByteArray());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Peticion interrumpida", e);
        }
    }
}
