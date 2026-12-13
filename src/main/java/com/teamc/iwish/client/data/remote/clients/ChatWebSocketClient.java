/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote.clients;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.core.ConnectionManager.Source;
import java.net.URI;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

/**
 *
 * @author youssefmohamed
 */
public class ChatWebSocketClient extends WebSocketClient {

    private static final Gson GSON = new Gson();
    private final Listener listener;
    private final ConnectionManager connectionManager;
    
    public interface Listener {
        void onConnected();

        void onJoined(int conversationId);

        void onNewMessage(JsonObject message);

        void onError(String error);

        void onDisconnected(String reason);
    }

    public ChatWebSocketClient(Listener listener, ConnectionManager connectionManager) {

        super(URI.create("ws://localhost:8001"));

        if (listener == null) {
            throw new IllegalArgumentException(
                    "Listener cannot be null."
            );
        }
        if (connectionManager == null) {
            throw new IllegalArgumentException("ConnectionManager cannot be null.");
        }

        this.listener = listener;
        this.connectionManager = connectionManager;
    }

    @Override
    public void onOpen(ServerHandshake handshake) {
        connectionManager.setAvailable(Source.WEBSOCKET, true);
        listener.onConnected();
    }

    @Override
    public void onMessage(String message) {
        try {
            JsonObject response = JsonParser.parseString(message)
                    .getAsJsonObject();

            String type = response.has("type")
                    ? response.get("type").getAsString()
                    : "";

            switch (type) {

                case "JOINED":
                    int conversationId = response
                            .get("conversationId")
                            .getAsInt();

                    listener.onJoined(conversationId);
                    break;

                case "NEW_MESSAGE":
                    JsonObject newMessage = response
                            .getAsJsonObject("message");

                    listener.onNewMessage(newMessage);
                    break;

                case "ERROR":
                    String error = response.has("message")
                            ? response.get("message").getAsString()
                            : "WebSocket error.";

                    listener.onError(error);
                    break;

                default:
                    listener.onError(
                            "Unknown WebSocket response: " + type
                    );
            }

        } catch (Exception e) {
            listener.onError(
                    "Failed to process WebSocket response: "
                            + e.getMessage()
            );
        }
    }

    @Override
    public void onClose(
            int code,
            String reason,
            boolean remote
    ) {
        connectionManager.setAvailable(Source.WEBSOCKET, false);
        listener.onDisconnected(reason);
    }

    @Override
    public void onError(Exception exception) {
        connectionManager.setAvailable(Source.WEBSOCKET, false);
        listener.onError(exception.getMessage() == null
                ? "WebSocket connection error."
                : exception.getMessage());
    }

    public void joinConversation(
            int conversationId,
            int userId
    ) {
        if (!isOpen()) {
            listener.onError("WebSocket is not connected.");
            return;
        }

        JsonObject request = new JsonObject();
        request.addProperty("type", "JOIN");
        request.addProperty("conversationId", conversationId);
        request.addProperty("userId", userId);

        send(GSON.toJson(request));
    }

    public void sendChatMessage(String content) {
        if (!isOpen()) {
            listener.onError("WebSocket is not connected.");
            return;
        }

        if (content == null || content.isBlank()) {
            return;
        }

        JsonObject request = new JsonObject();
        request.addProperty("type", "MESSAGE");
        request.addProperty("content", content.trim());

        send(GSON.toJson(request));
    }
}