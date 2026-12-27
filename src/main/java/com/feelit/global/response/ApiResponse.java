
package com.feelit.global.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiResponse<T>(
        boolean success,
        String code,
        String message,
        T data) {

    public static <T> ApiResponse<T> success(
            String code, String message, T data) {
        return new ApiResponse<>(true, code, message, data);
    }

    public static ApiResponse<Void> success(
            String code, String message) {
        return new ApiResponse<>(true, code, message, null);
    }

    public static ApiResponse<Void> failure(
            String code, String message) {
        return new ApiResponse<>(false, code, message, null);
    }
}
