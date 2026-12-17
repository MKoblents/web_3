package org.example.servlet;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.dto.HistoryItem;
import org.example.json.JsonResponseWriter;
import org.example.service.HistoryService;
import org.example.service.SessionService;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.DateTimeException;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryExportServlet extends HttpServlet {

    private static final String CSV_HEADER =
            "id,x,y,r,hit,area_version_id,area_version_number,checked_at,execution_time_ns\r\n";

    @Inject
    private HistoryService historyService;

    @Inject
    private SessionService sessionService;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        Long userId = requireUserId(request, response);
        if (userId == null) {
            return;
        }

        DateTimeFormatter dateFormat;
        try {
            dateFormat = getDateFormat(request);
        } catch (DateTimeException e) {
            JsonResponseWriter.writeError(response, HttpServletResponse.SC_BAD_REQUEST, "Invalid time zone");
            return;
        }

        List<HistoryItem> batch = historyService.getExportBatch(userId, null);
        setCsvHeaders(response);

        var writer = new OutputStreamWriter(response.getOutputStream(), StandardCharsets.UTF_8);
        writer.write(CSV_HEADER);

        while (!batch.isEmpty()) {
            for (HistoryItem item : batch) {
                writer.write(toCsvRow(item, dateFormat));
            }

            batch = historyService.getExportBatch(userId, batch.get(batch.size() - 1));
        }

        writer.flush();
    }

    @Override
    protected void doHead(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (requireUserId(request, response) == null) {
            return;
        }

        try {
            getDateFormat(request);
            setCsvHeaders(response);
        } catch (DateTimeException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        }
    }

    private DateTimeFormatter getDateFormat(HttpServletRequest request) {
        String timeZone = request.getParameter("timeZone");
        return timeZone == null ? DateTimeFormatter.ISO_INSTANT
                : DateTimeFormatter.ISO_OFFSET_DATE_TIME.withZone(ZoneId.of(timeZone));
    }

    private Long requireUserId(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            return sessionService.requireUserId(request);
        } catch (SecurityException e) {
            if ("HEAD".equals(request.getMethod())) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            } else {
                JsonResponseWriter.writeError(response, HttpServletResponse.SC_UNAUTHORIZED, "Authentication required");
            }
            return null;
        }
    }

    private void setCsvHeaders(HttpServletResponse response) {
        response.setContentType("text/csv");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader("Content-Disposition", "attachment; filename=\"history.csv\"");
        response.setHeader("Cache-Control", "no-store");
    }

    private String toCsvRow(HistoryItem item, DateTimeFormatter dateFormat) {
        return item.id() + "," + item.x() + "," + item.y() + "," + item.r() + "," + item.hit()
                + "," + item.areaVersionId() + "," + item.areaVersionNumber() + "," + dateFormat.format(item.checkedAt())
                + "," + item.executionTimeNs() + "\r\n";
    }
}
