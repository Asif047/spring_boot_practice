package com.asif047.Practice.util;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ApiResponse<T> {
    private int status;
    private String message;
    private T data;
    private String error;
    private Object meta; // Can be used for pagination, etc.

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .build();
    }

    public static <T> ApiResponse<T> success(String message, T data, Object meta) {
        return ApiResponse.<T>builder()
                .status(HttpStatus.OK.value())
                .message(message)
                .data(data)
                .meta(meta)
                .build();
    }

    public static <T> ApiResponse<T> error(HttpStatus status, String message, String error) {
        return ApiResponse.<T>builder()
                .status(status.value())
                .message(message)
                .error(error)
                .build();
    }

    public static <T> ApiResponse<T> error(HttpStatus status, String message, String error, T data) {
        return ApiResponse.<T>builder()
                .status(status.value())
                .message(message)
                .error(error)
                .data(data)
                .build();
    }
}
