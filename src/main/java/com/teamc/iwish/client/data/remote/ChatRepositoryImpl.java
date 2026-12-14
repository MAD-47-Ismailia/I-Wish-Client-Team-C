/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.domain.entity.ChatConversation;
import com.teamc.iwish.client.domain.entity.ChatMessage;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

/**
 *
 * @author youssefmohamed
 */
public class ChatRepositoryImpl implements ChatRepository {

    private final ApiClient apiClient;
    private final Gson gson = new Gson();
    private final ConnectionManager connectionManager;

    public ChatRepositoryImpl(
            ApiClient apiClient,
            ConnectionManager connectionManager) {

        this.apiClient = apiClient;
        this.connectionManager = connectionManager;
    }
    @Override
    public List<ChatConversation> getConversations(int userId)
            throws IOException {

        JsonObject request = new JsonObject();
        request.addProperty("userId", userId);

        ApiResponse response = apiClient.post(
                "/chats/conversations",
                gson.toJson(request)
        );

        System.out.println("Request endpoint: /chats/conversations");
System.out.println("Request body: " + gson.toJson(request));
System.out.println("Response status: " + response.getStatusCode());
System.out.println("Response body: " + response.getBody());
        ensureSuccessful(response);

        JsonObject body = parseBody(response);

        Type listType = new TypeToken<List<ChatConversation>>() {
        }.getType();

        return gson.fromJson(
                body.getAsJsonArray("conversations"),
                listType
        );
    }

    @Override
    public ChatConversation createPrivateChat(
            int user1Id,
            int user2Id,
            int createdBy
    ) throws IOException {

        JsonObject request = new JsonObject();
        request.addProperty("user1Id", user1Id);
        request.addProperty("user2Id", user2Id);
        request.addProperty("createdBy", createdBy);

        ApiResponse response = apiClient.post(
                "/chats/private/create",
                gson.toJson(request)
        );

        ensureSuccessful(response);

        JsonObject body = parseBody(response);

        return gson.fromJson(
                body.getAsJsonObject("conversation"),
                ChatConversation.class
        );
    }

    @Override
    public ChatConversation joinSecretChat(
            int wishOwnerId,
            int productId,
            int userId
    ) throws IOException {

        JsonObject request = new JsonObject();
        request.addProperty("wishOwnerId", wishOwnerId);
        request.addProperty("productId", productId);
        request.addProperty("userId", userId);

        ApiResponse response = apiClient.post(
                "/chats/secret/join",
                gson.toJson(request)
        );

        ensureSuccessful(response);

        JsonObject body = parseBody(response);

        return gson.fromJson(
                body.getAsJsonObject("conversation"),
                ChatConversation.class
        );
    }

    @Override
    public List<ChatMessage> getMessages(
            int conversationId,
            int userId,
            int limit,
            int offset
    ) throws IOException {

        JsonObject request = new JsonObject();
        request.addProperty("conversationId", conversationId);
        request.addProperty("userId", userId);
        request.addProperty("limit", limit);
        request.addProperty("offset", offset);

        ApiResponse response = apiClient.post(
                "/chats/messages",
                gson.toJson(request)
        );

        ensureSuccessful(response);

        JsonObject body = parseBody(response);

        Type listType = new TypeToken<List<ChatMessage>>() {
        }.getType();

        return gson.fromJson(
                body.getAsJsonArray("messages"),
                listType
        );
    }

    @Override
    public ChatMessage sendMessage(
            int conversationId,
            int userId,
            String content
    ) throws IOException {

        JsonObject request = new JsonObject();
        request.addProperty("conversationId", conversationId);
        request.addProperty("userId", userId);
        request.addProperty("content", content);

        ApiResponse response = apiClient.post(
                "/chats/messages/send",
                gson.toJson(request)
        );

        ensureSuccessful(response);

        JsonObject body = parseBody(response);

        return gson.fromJson(
                body.getAsJsonObject("data"),
                ChatMessage.class
        );
    }

    private void ensureSuccessful(ApiResponse response) throws IOException {
        if (response == null) {
            throw new IOException("Server returned a null response.");
        }

        if (!response.isSuccess()) {
            throw new IOException(
                    "Server returned status "
                    + response.getStatusCode()
                    + ". Response body: "
                    + response.getBody()
            );
        }
    }

    private JsonObject parseBody(ApiResponse response)
            throws IOException {

        try {
            return JsonParser.parseString(response.getBody())
                    .getAsJsonObject();

        } catch (Exception e) {
            throw new IOException(
                    "Invalid response received from server.",
                    e
            );
        }
    }
}