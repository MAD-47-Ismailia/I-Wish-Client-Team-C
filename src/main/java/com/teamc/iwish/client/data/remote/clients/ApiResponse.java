package com.teamc.iwish.client.data.remote.clients;

public class ApiResponse {

    private final int statusCode;   
    private final String body;
    private final String error;

    private ApiResponse(int statusCode, String body, String error) {
        this.statusCode = statusCode;
        this.body = body;
        this.error = error;
    }

    // server answered 
    static ApiResponse answer(int statusCode, String body) {
        return new ApiResponse(statusCode, body, null);
    }

    // server REfused
    static ApiResponse failure(String error) {
        return new ApiResponse(-1, "", error);
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }

    public boolean isSuccess() {
        return statusCode >= 200 && statusCode < 300;
    }

    // no answer at all
    public boolean isNetworkError() {
        return statusCode == -1;
    }

    public String getError() {
        if (error != null) {
            return error;
        }
        if (!isSuccess()) {
            return "Server returned status " + statusCode;
        }
        return "";
    }

    @Override
    public String toString() {
        return "ApiResponse{status=" + statusCode + ", body=" + body + ", error=" + error + "}";
    }
}