package com.jsubsidy.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResult<T> {
    private int code;
    private String message;
    private T data;

    public static <T> ApiResult<T> success(T data) {
        return ApiResult.<T>builder().code(200).message("success").data(data).build();
    }

    public static <T> ApiResult<T> success(String message, T data) {
        return ApiResult.<T>builder().code(200).message(message).data(data).build();
    }

    public static <T> ApiResult<T> error(int code, String message) {
        return ApiResult.<T>builder().code(code).message(message).data(null).build();
    }

    public static <T> ApiResult<T> error(String message) {
        return ApiResult.<T>builder().code(500).message(message).data(null).build();
    }
}
