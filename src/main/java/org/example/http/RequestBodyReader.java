package org.example.http;

import jakarta.servlet.http.HttpServletRequest;

import org.example.config.ApiLimits;
import org.example.exception.RequestTooLargeException;

import java.io.IOException;

public final class RequestBodyReader {

    private RequestBodyReader() {
    }

    public static byte[] read(HttpServletRequest request) throws IOException {
        long length = request.getContentLengthLong();

        if (length > ApiLimits.MAX_REQUEST_BYTES) {
            throw new RequestTooLargeException("Request body is too large");
        }

        byte[] body = request.getInputStream().readNBytes(ApiLimits.MAX_REQUEST_BYTES + 1);

        if (body.length > ApiLimits.MAX_REQUEST_BYTES) {
            throw new RequestTooLargeException("Request body is too large");
        }

        return body;
    }
}