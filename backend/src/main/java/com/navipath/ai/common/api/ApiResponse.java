package com.navipath.ai.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {

    private boolean success;
    private T data;
    private String message;
    private PageMeta meta;
    private String requestId;

    public ApiResponse() {
    }

    public ApiResponse(boolean success, T data, String message, PageMeta meta, String requestId) {
        this.success = success;
        this.data = data;
        this.message = message;
        this.meta = meta;
        this.requestId = requestId;
    }

    public static <T> ApiResponse<T> ok(T data, String requestId) {
        return new ApiResponse<>(true, data, null, null, requestId);
    }

    public static <T> ApiResponse<T> ok(T data, String message, String requestId) {
        return new ApiResponse<>(true, data, message, null, requestId);
    }

    public static <T> ApiResponse<T> paginated(T data, PageMeta meta, String requestId) {
        return new ApiResponse<>(true, data, null, meta, requestId);
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public PageMeta getMeta() {
        return meta;
    }

    public void setMeta(PageMeta meta) {
        this.meta = meta;
    }

    public String getRequestId() {
        return requestId;
    }

    public void setRequestId(String requestId) {
        this.requestId = requestId;
    }
}
