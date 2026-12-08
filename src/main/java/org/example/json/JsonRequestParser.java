package org.example.json;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.json.Json;
import jakarta.json.JsonObject;
import jakarta.json.JsonReader;
import jakarta.json.JsonValue;

import org.example.config.ApiLimits;
import org.example.dto.CheckRequest;
import org.example.exception.InvalidCheckRequestException;

import java.io.Reader;
import java.util.ArrayList;
import java.util.List;
@ApplicationScoped
public class JsonRequestParser {

    public List<CheckRequest> parse(Reader input) {

        try (JsonReader reader = Json.createReader(input)) {

            JsonValue value = reader.readValue();

            return switch (value.getValueType()) {
                case OBJECT -> List.of(
                        parsePoint(value.asJsonObject())
                );

                case ARRAY -> parseBatch(value);

                default -> throw new InvalidCheckRequestException(
                        "Expected JSON object or array"
                );
            };
        }
    }

    private List<CheckRequest> parseBatch(JsonValue value) {

        var array = value.asJsonArray();

        if (array.isEmpty() || array.size() > ApiLimits.MAX_BATCH_SIZE) {
            throw new InvalidCheckRequestException(
                    "Batch must contain between 1 and " + ApiLimits.MAX_BATCH_SIZE + " points"
            );
        }

        List<CheckRequest> requests = new ArrayList<>();

        for (JsonValue item : array) {

            if (item.getValueType() != JsonValue.ValueType.OBJECT) {
                throw new InvalidCheckRequestException(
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
            throw new InvalidCheckRequestException(
                    name + " must be a number"
            );
        }

        return object.getJsonNumber(name).doubleValue();
    }
}
