package com.teamc.iwish.client.data.remote;

public class ConnTest {
    public static void main(String[] args) {
        ApiClient api = new ApiClient();
        ApiResponse res = api.get("/USER");
        System.out.println(res);
    }
}