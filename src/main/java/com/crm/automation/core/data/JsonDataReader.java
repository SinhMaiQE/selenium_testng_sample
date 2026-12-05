package com.crm.automation.core.data;

import com.crm.automation.core.config.Config;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * Reads JSON test data from the classpath into typed objects (classes or records).
 * String values may contain {@code ${config.key}} placeholders, resolved through {@link Config},
 * so environment-specific values and secrets never have to be copied into data files.
 */
public final class JsonDataReader {

    private static final Gson GSON = new Gson();

    private JsonDataReader() {
    }

    public static <T> T read(String classpathResource, Class<T> type) {
        return GSON.fromJson(resolvePlaceholders(parse(classpathResource)), type);
    }

    private static JsonElement parse(String resource) {
        InputStream in = JsonDataReader.class.getClassLoader().getResourceAsStream(resource);
        if (in == null) {
            throw new IllegalStateException("Test data file not found on classpath: " + resource);
        }
        try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read test data file: " + resource, e);
        }
    }

    private static JsonElement resolvePlaceholders(JsonElement el) {
        if (el.isJsonObject()) {
            JsonObject out = new JsonObject();
            for (Map.Entry<String, JsonElement> e : el.getAsJsonObject().entrySet()) {
                out.add(e.getKey(), resolvePlaceholders(e.getValue()));
            }
            return out;
        }
        if (el.isJsonArray()) {
            JsonArray out = new JsonArray();
            el.getAsJsonArray().forEach(item -> out.add(resolvePlaceholders(item)));
            return out;
        }
        if (el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            return new JsonPrimitive(Config.resolve(el.getAsString()));
        }
        return el;
    }
}
