package com.nsnn.andante.upload.util;

import java.util.HashMap;
import java.util.Map;

public class MimeTypeMapper {
    private static final Map<String, String> MIME_TYPE_TO_EXTENSION = new HashMap<>();

    static {
        MIME_TYPE_TO_EXTENSION.put("image/png", "png");
        MIME_TYPE_TO_EXTENSION.put("image/jpeg", "jpg");
        MIME_TYPE_TO_EXTENSION.put("image/jpg", "jpg");
        MIME_TYPE_TO_EXTENSION.put("image/bmp", "bmp");
        MIME_TYPE_TO_EXTENSION.put("image/webp", "webp");
        MIME_TYPE_TO_EXTENSION.put("image/svg", "svg");

        MIME_TYPE_TO_EXTENSION.put("video/mp4", "mp4");
        MIME_TYPE_TO_EXTENSION.put("video/x-msvideo", "avi");
        MIME_TYPE_TO_EXTENSION.put("video/quicktime", "mov");
        MIME_TYPE_TO_EXTENSION.put("video/webm", "webm");
        MIME_TYPE_TO_EXTENSION.put("video/x-matroska", "mkv");
        MIME_TYPE_TO_EXTENSION.put("video/3gpp", "3gp");
        MIME_TYPE_TO_EXTENSION.put("video/x-ms-wmv", "wmv");
        MIME_TYPE_TO_EXTENSION.put("video/x-flv", "flv");

        MIME_TYPE_TO_EXTENSION.put("audio/mpeg", "mp3");
        MIME_TYPE_TO_EXTENSION.put("audio/wav", "wav");
        MIME_TYPE_TO_EXTENSION.put("application/pdf", "pdf");
    }

    public static String getExtension(String contentType) {
        return MIME_TYPE_TO_EXTENSION.getOrDefault(contentType, "");
    }
}
