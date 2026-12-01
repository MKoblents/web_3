package org.example.json;

import jakarta.json.Json;
import jakarta.json.JsonValue;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public final class JsonResponseWriter {

    private JsonResponseWriter() {
    }

    public static void write(
            HttpServletResponse response,
            int status,
            JsonValue body
    ) throws IOException {
        writeSerialized(response, status, body.toString());
    }

    public static void writeSerialized(HttpServletResponse response, int status, String body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        response.getWriter().write(body);
    }

    public static void writeError(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        var body = Json.createObjectBuilder()
                .add("error", message)
                .build();

        write(response, status, body);
    }
}
