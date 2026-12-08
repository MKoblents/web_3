package org.example.servlet;

import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dto.GraphPoint;
import org.example.json.JsonResponseWriter;
import org.example.service.HistoryService;
import org.example.service.SessionService;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

public class HistoryPointsServlet extends HttpServlet {

    @Inject
    private HistoryService historyService;

    @Inject
    private SessionService sessionService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<GraphPoint> points;
        try {
            long areaVersionId = Long.parseLong(request.getParameter("areaVersionId"));
            double radius = Double.parseDouble(Objects.toString(request.getParameter("r"), ""));
            points = historyService.getGraphPoints(sessionService.requireUserId(request), areaVersionId, radius);
        } catch (IllegalArgumentException e) {
            JsonResponseWriter.writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid area version or radius");
            return;
        } catch (SecurityException e) {
            JsonResponseWriter.writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required");
            return;
        }

        var result = Json.createArrayBuilder();
        for (GraphPoint point : points) {
            result.add(Json.createObjectBuilder().add("x", point.x()).add("y", point.y()).add("hit", point.hit()));
        }
        JsonResponseWriter.write(response, HttpServletResponse.SC_OK, result.build());
    }
}
