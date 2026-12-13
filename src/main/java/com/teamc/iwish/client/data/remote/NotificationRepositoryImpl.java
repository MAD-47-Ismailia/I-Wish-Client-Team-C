/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;

import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.teamc.iwish.client.domain.entity.Notification;
import com.teamc.iwish.client.domain.repository.NotificationRepository;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

/**
 *
 * @author DAR_MR
 */
public class NotificationRepositoryImpl implements NotificationRepository {

    private final ApiClient apiClient;
    private final Gson gson = new Gson();

    public NotificationRepositoryImpl(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public List<Notification> getNotifications(int userId) throws IOException {
        ApiResponse response = apiClient.get("notifications?userId=" + userId);

        if (!response.isSuccess()) {
            throw new IOException(response.getError());
        }

        
        Type listType = new TypeToken<List<Notification>>() {}.getType();
        return gson.fromJson(response.getBody(), listType);
    }
}