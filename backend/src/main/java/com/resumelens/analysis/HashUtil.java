package com.resumelens.analysis;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class HashUtil {
    private HashUtil() {}

    public static String sha256(String resumeText, String jobDescription, String modelName) {
        String normalized = normalize(resumeText) + "\n---\n" + normalize(jobDescription) + "\n---\n" + modelName;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(normalized.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }

    private static String normalize(String input) {
        return input.replace("\r\n", "\n").trim();
    }
}