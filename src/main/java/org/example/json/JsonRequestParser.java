package org.example.json;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;

import org.example.dto.CheckRequest;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
@ApplicationScoped
public class JsonRequestParser {

    private static final int MAX_BATCH_SIZE = 500;

    public List<CheckRequest> parse(Reader input) {

        try (JsonReader reader = Json.createReader(input)) {

            JsonValue value = reader.readValue();

            return switch (value.getValueType()) {
                case OBJECT -> List.of(
                        parsePoint(value.asJsonObject())
                );

                case ARRAY -> parseBatch(value);

                default -> throw new IllegalArgumentException(
                        "Expected JSON object or array"
                );
            };
        }
    }

    private List<CheckRequest> parseBatch(JsonValue value) {

        var array = value.asJsonArray();

        if (array.isEmpty() || array.size() > MAX_BATCH_SIZE) {
            throw new IllegalArgumentException(
                    "Batch must contain between 1 and 500 points"
            );
        }

        List<CheckRequest> requests = new ArrayList<>();

        for (JsonValue item : array) {

            if (item.getValueType() != JsonValue.ValueType.OBJECT) {
                throw new IllegalArgumentException(
                        "Each point must be a JSON object"
                );
            }

            requests.add(parsePoint(item.asJsonObject()));
        }

        return requests;
    }

    private CheckRequest parsePoint(JsonObject object) {

        return new CheckRequest(
                readNumber(object, "x"),
                readNumber(object, "y"),
                readNumber(object, "r")
        );
    }

    private Double readNumber(JsonObject object, String name) {

        JsonValue value = object.get(name);

        if (value == null || value == JsonValue.NULL) {
            return null;
        }

        if (value.getValueType() != JsonValue.ValueType.NUMBER) {
            throw new IllegalArgumentException(
                    name + " must be a number"
            );
        }

        return object.getJsonNumber(name).doubleValue();
    }
}