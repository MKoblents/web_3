package org.example.servlet;

import jakarta.json.*;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.ConstraintViolation;

import org.example.dto.CheckRequest;
import org.example.dto.CheckResponse;
import org.example.json.JsonRequestParser;
import org.example.json.JsonResponseWriter;
import org.example.logic.AreaChecker;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class AreaCheckServlet extends HttpServlet {

    private final JsonRequestParser parser = new JsonRequestParser();
    private final AreaChecker areaChecker = new AreaChecker();
    private ValidatorFactory validatorFactory;
    private Validator validator;

    @Override
    public void init() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        if (!isJsonRequest(request)) {
            JsonResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_UNSUPPORTED_MEDIA_TYPE,
                    "Content-Type must be application/json"
            );
            return;
        }

        request.setCharacterEncoding("UTF-8");

        List<CheckRequest> requests;

        try {
            requests = parser.parse(request.getReader());
        } catch (IllegalArgumentException e) {
            JsonResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    e.getMessage()
            );
            return;
        } catch (JsonException e) {
            JsonResponseWriter.writeError(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid JSON"
            );
            return;
        }

        var errors = validateRequests(requests);

        if (!errors.isEmpty()) {
            var body = Json.createObjectBuilder()
                    .add("error", "Validation failed")
                    .add("details", errors)
                    .build();

            JsonResponseWriter.write(
                    response,
                    HttpServletResponse.SC_BAD_REQUEST,
                    body
            );
            return;
        }

        List<CheckResponse> results = calculateResults(requests);
        JsonArrayBuilder resultArray = Json.createArrayBuilder();

        for (CheckResponse result : results) {
            resultArray.add(toJson(result));
        }

        JsonResponseWriter.write(
                response,
                HttpServletResponse.SC_OK,
                resultArray.build()
        );
    }

    private boolean isJsonRequest(
            HttpServletRequest request
    ) {
        String contentType = request.getContentType();

        return contentType != null
                && "application/json".equalsIgnoreCase(
                contentType.split(";", 2)[0].trim()
        );
    }

    private JsonArray validateRequests(
            List<CheckRequest> requests
    ) {
        JsonArrayBuilder errors = Json.createArrayBuilder();

        for (int i = 0; i < requests.size(); i++) {

            Set<ConstraintViolation<CheckRequest>> violations = validator.validate(requests.get(i));

            for (var violation : violations) {

                errors.add(Json.createObjectBuilder()
                        .add("index", i)
                        .add("field",
                                violation.getPropertyPath().toString())
                        .add("message",
                                violation.getMessage()));
            }
        }

        return errors.build();
    }

    private List<CheckResponse> calculateResults(
            List<CheckRequest> requests
    ) {
        List<CheckResponse> results = new ArrayList<>();

        for (CheckRequest request : requests) {

            boolean hit = areaChecker.isHit(
                    request.toPoint(),
                    request.r()
            );

            results.add(new CheckResponse(
                    request.x(),
                    request.y(),
                    request.r(),
                    hit
            ));
        }

        return results;
    }

    private JsonObject toJson(CheckResponse result) {

        return Json.createObjectBuilder()
                .add("x", result.x())
                .add("y", result.y())
                .add("r", result.r())
                .add("hit", result.hit())
                .build();
    }

    @Override
    public void destroy() {
        if (validatorFactory != null) {
            validatorFactory.close();
        }
    }
}