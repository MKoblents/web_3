package org.example.servlet;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonArrayBuilder;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.exception.IdempotencyConflictException;
import org.example.exception.InvalidCheckRequestException;
import org.example.exception.PointValidationException;
import org.example.exception.RequestTooLargeException;
import org.example.http.RequestBodyReader;
import org.example.json.JsonResponseWriter;
import org.example.service.AreaCheckApiService;
import org.example.service.SessionService;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;

public class AreaCheckServlet extends HttpServlet {

    private static final String IDEMPOTENCY_KEY = "Idempotency-Key";
    private static final int MAX_KEY_LENGTH = 255;

    @Inject
    private SessionService sessionService;

    @Inject
    private AreaCheckApiService areaCheckApiService;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (!isJsonRequest(request)) {
            JsonResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "Content-Type must be application/json"
            );
            return;
        }

        String result;
        try {
            Long userId = sessionService.requireUserId(request);
            String key = readIdempotencyKey(request);
            byte[] body = RequestBodyReader.read(request);
            result = areaCheckApiService.check(userId, key, body);
        } catch (RequestTooLargeException e) {
            JsonResponseWriter.writeError(response, 413, e.getMessage());
            return;
        } catch (CharacterCodingException e) {
            JsonResponseWriter.writeError(response, 400, "Invalid UTF-8 encoding");
            return;
        } catch (PointValidationException e) {
            writeValidationError(response, e);
            return;
        } catch (IdempotencyConflictException e) {
            JsonResponseWriter.writeError(response, HttpServletResponse.SC_CONFLICT, e.getMessage());
            return;
        } catch (InvalidCheckRequestException e) {
            JsonResponseWriter.writeError(response, 400, e.getMessage());
            return;
        } catch (JsonException e) {
            JsonResponseWriter.writeError(response, 400, "Invalid JSON");
            return;
        } catch (SecurityException e) {
            JsonResponseWriter.writeError(response, 401, "Authentication required");
            return;
        }

        JsonResponseWriter.writeSerialized(response, HttpServletResponse.SC_OK, result);
    }

    private String readIdempotencyKey(HttpServletRequest request) {
        var values = request.getHeaders(IDEMPOTENCY_KEY);
        if (!values.hasMoreElements()) {
            return null;
        }

        String key = values.nextElement();
        if (values.hasMoreElements() || key.isEmpty() || key.length() > MAX_KEY_LENGTH
                || !key.chars().allMatch(c -> c >= '!' && c <= '~' && c != ',')) {
            throw new InvalidCheckRequestException("Invalid Idempotency-Key");
        }

        return key;
    }

    private boolean isJsonRequest(HttpServletRequest request) {
        String contentType = request.getContentType();

        return contentType != null
                && "application/json".equalsIgnoreCase(contentType.split(";", 2)[0].trim());
    }

    private void writeValidationError(HttpServletResponse response, PointValidationException exception) throws IOException {
        JsonArrayBuilder errors = Json.createArrayBuilder();

        for (var error : exception.getErrors()) {
            errors.add(Json.createObjectBuilder()
                    .add("index", error.index())
                    .add("field", error.field())
                    .add("message", error.message()));
        }

        JsonObject body = Json.createObjectBuilder()
                .add("error", exception.getMessage())
                .add("details", errors)
                .build();

        JsonResponseWriter.write(response, HttpServletResponse.SC_BAD_REQUEST, body);
    }
}
