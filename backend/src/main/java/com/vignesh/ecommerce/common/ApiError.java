package com.vignesh.ecommerce.common;

import java.time.Instant;
import java.util.List;

/**
 * Consistent error envelope returned by GlobalExceptionHandler.
 * See docs/DESIGN.md §6.
 */
public record ApiError(
    Instant timestamp,
    int status,
    String error,
    String message,
    String path,
    List<String> details
) {
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(Instant.now(), status, error, message, path, List.of());
    }

    public static ApiError of(int status, String error, String message, String path, List<String> details) {
        return new ApiError(Instant.now(), status, error, message, path, details);
    }
}
