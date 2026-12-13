package com.teamc.iwish.client.data.remote;

import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.data.remote.clients.ApiClient;

public class ConnTest {
    public static void main(String[] args) {
        ApiClient api = new ApiClient(new ConnectionManager());
        ApiResponse res = api.get("/USER");
        System.out.println(res);
    }
}