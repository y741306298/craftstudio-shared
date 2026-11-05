package com.piliofpala.craftstudio.shared.interfaces.base.dto.resp;

public class ApiResponse<T> {
    public interface RepStatusCode {
        //通用状态码
        int success = 200;
        int badParams = 400;
        int unAuth = 401;
        int loginExpired = 40101;
        int forbidden = 403;
        int serviceError = 500;

        //业务状态码
    }

    private int code = RepStatusCode.success;
    private String message = "success";
    private T data;
    private long timestamp = System.currentTimeMillis();

    public int getCode() {
        return code;
    }

    public void setCode(int code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    // 成功-无定制返回数据，统一 "success" 字符串
    public static ApiResponse<String> success() {
        ApiResponse<String> response = new ApiResponse<>();
        response.setData("success");
        return response;
    }

    // 成功-定制返回数据
    public static <T> ApiResponse<T> success(T data) {
        ApiResponse<T> response = new ApiResponse<>();
        response.setData(data);
        return response;
    }

    //失败
    public static ApiResponse<String> fail(int code, String message) {
        ApiResponse<String> response = new ApiResponse<>();
        response.setCode(code);
        response.setMessage(message);
        return response;
    }
}
