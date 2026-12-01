package org.example.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.json.Json;
import jakarta.transaction.Transactional;
import org.example.dto.CheckResponse;
import org.example.json.JsonRequestParser;
import org.example.repository.CheckIdempotencyRepository;

import java.io.StringReader;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@ApplicationScoped
public class AreaCheckApiService {

    @Inject
    private JsonRequestParser parser;

    @Inject
    private AreaCheckService areaCheckService;

    @Inject
    private CheckIdempotencyRepository idempotencyRepository;

    @Transactional(rollbackOn = Exception.class)
    public String check(Long userId, String key, byte[] body) throws CharacterCodingException {
        if (key == null) {
            return checkAndSerialize(userId, body);
        }

        String requestHash = fingerprint(body);
        if (!idempotencyRepository.claim(userId, key, requestHash)) {
            return idempotencyRepository.findResponse(userId, key, requestHash);
        }

        String response = checkAndSerialize(userId, body);
        idempotencyRepository.saveResponse(userId, key, response);
        return response;
    }

    private String checkAndSerialize(Long userId, byte[] body) throws CharacterCodingException {
        String json = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(body)).toString();
        var requests = parser.parse(new StringReader(json));
        var resultArray = Json.createArrayBuilder();

        for (CheckResponse result : areaCheckService.checkBatch(userId, requests)) {
            resultArray.add(Json.createObjectBuilder()
                    .add("x", result.x())
                    .add("y", result.y())
                    .add("r", result.r())
                    .add("hit", result.hit())
                    .add("areaVersionId", result.areaVersionId())
                    .add("areaVersionNumber", result.areaVersionNumber()));
        }

        return resultArray.build().toString();
    }

    private String fingerprint(byte[] body) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(body));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is unavailable", e);
        }
    }
}
