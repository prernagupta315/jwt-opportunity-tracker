package com.prerna.opportunitytracker.common;

import java.time.Instant;
import java.util.List;

/**
 * Uniform API error body returned by {@link GlobalExceptionHandler}.
 */
public record ApiError(
        int status,
        String error,
        String message,
        String path,
        Instant timestamp,
        List<String> fieldErrors
) {
    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(status, error, message, path, Instant.now(), List.of());
    }

    public static ApiError withFields(int status, String error, String message,
                                      String path, List<String> fields) {
        return new ApiError(status, error, message, path, Instant.now(), fields);
    }
}
