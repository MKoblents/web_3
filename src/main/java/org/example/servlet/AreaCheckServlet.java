package org.example.servlet;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.json.JsonException;
import jakarta.json.JsonObject;
import jakarta.json.JsonArrayBuilder;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.dto.CheckRequest;
import org.example.dto.CheckResponse;
import org.example.exception.RequestTooLargeException;
import org.example.http.RequestBodyReader;
import org.example.json.JsonRequestParser;
import org.example.json.JsonResponseWriter;
import org.example.exception.PointValidationException;
import org.example.service.AreaCheckService;
import org.example.service.SessionService;

import java.io.IOException;
import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class AreaCheckServlet extends HttpServlet {

    @Inject
    private JsonRequestParser parser;

    @Inject
    private SessionService sessionService;

    @Inject
    private AreaCheckService areaCheckService;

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

        List<CheckRequest> requests;

        try {
            byte[] body = RequestBodyReader.read(request);
            String json = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(body)).toString();

            requests = parser.parse(new StringReader(json));
        } catch (RequestTooLargeException e) {
            JsonResponseWriter.writeError(response, 413, e.getMessage());
            return;
        } catch (CharacterCodingException e) {
            JsonResponseWriter.writeError(response, 400, "Invalid UTF-8 encoding");
            return;
        } catch (IllegalArgumentException e) {
            JsonResponseWriter.writeError(response, 400, e.getMessage());
            return;
        } catch (JsonException e) {
            JsonResponseWriter.writeError(response, 400, "Invalid JSON");
            return;
        }

        List<CheckResponse> results;

        try {
            results = areaCheckService.checkBatch(
                    sessionService.requireUserId(request),
                    requests
            );
        } catch (PointValidationException e) {
            writeValidationError(response, e);
            return;
        } catch (IllegalArgumentException e) {
            JsonResponseWriter.writeError(response, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
            return;
        } catch (SecurityException e) {
            JsonResponseWriter.writeError(response, 401, "Authentication required");
            return;
        }

        JsonArrayBuilder resultArray = Json.createArrayBuilder();

        for (CheckResponse result : results) {
            resultArray.add(toJson(result));
        }

        JsonResponseWriter.write(response, HttpServletResponse.SC_OK, resultArray.build());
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

    private JsonObject toJson(CheckResponse result) {
        return Json.createObjectBuilder()
                .add("x", result.x())
                .add("y", result.y())
                .add("r", result.r())
                .add("hit", result.hit())
                .add("areaVersionId", result.areaVersionId())
                .add("areaVersionNumber", result.areaVersionNumber())
                .build();
    }
}