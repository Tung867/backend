package com.unispace.dto.response;

/** 프론트엔드가 기대하는 공통 응답 포맷 { success, message, data } */
public record ApiResponse<T>(boolean success, String message, T data) {
    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(true, null, data);
    }
    public static <T> ApiResponse<T> ok() {
        return new ApiResponse<>(true, null, null);
    }
    public static <T> ApiResponse<T> fail(String message) {
        return new ApiResponse<>(false, message, null);
    }
}
