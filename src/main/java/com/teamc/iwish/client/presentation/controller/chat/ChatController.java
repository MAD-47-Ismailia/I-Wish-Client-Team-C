/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.chat;

import com.google.gson.JsonObject;
import com.teamc.iwish.client.data.remote.clients.ChatWebSocketClient;
import com.teamc.iwish.client.domain.entity.ChatConversation;
import com.teamc.iwish.client.domain.entity.ChatMessage;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import com.teamc.iwish.client.core.ConnectionManager;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class ChatController implements Initializable {

    private final Navigator navigator;
    private final ChatRepository chatRepository;
    private ChatWebSocketClient webSocketClient;
    private static Integer conversationToOpen;

    public static void openOnLoad(Integer conversationId) {
        conversationToOpen = conversationId;
    }

    private List<ChatConversation> allConversations = new ArrayList<>();
    private ChatConversation selectedConversation;
    private final ConnectionManager connectionManager;
    private String activeFilter = "ALL";
    private boolean historyLoaded = false;
    private final Set<Integer> displayedMessageIds = new HashSet<>();

    @FXML
    private VBox conversationList;
    @FXML
    private VBox emptyState;
    @FXML
    private VBox chatContent;
    @FXML
    private Label chatName;
    @FXML
    private Label chatSubtitle;
    @FXML
    private Label chatStatus;
    @FXML
    private VBox messagesContainer;
    @FXML
    private ScrollPane messagesScroll;
    @FXML
    private TextField messageInput;
    @FXML
    private Button allFilterButton;
    @FXML
    private Button privateFilterButton;
    @FXML
    private Button secretFilterButton;

    public ChatController(
            Navigator navigator,
            ChatRepository chatRepository,
            ConnectionManager connectionManager
    ) {
        this.navigator = navigator;
        this.chatRepository = chatRepository;
        this.connectionManager = connectionManager;
    }

    @Override
    public void initialize(
            java.net.URL url,
            java.util.ResourceBundle rb
    ) {
        showEmptyState();
        initializeWebSocket();
        loadConversations();
    }

    private void showEmptyState() {
        emptyState.setVisible(true);
        emptyState.setManaged(true);

        chatContent.setVisible(false);
        chatContent.setManaged(false);
    }

    private void showChat() {
        emptyState.setVisible(false);
        emptyState.setManaged(false);

        chatContent.setVisible(true);
        chatContent.setManaged(true);
    }

    private void initializeWebSocket() {
        webSocketClient = new ChatWebSocketClient(
                new ChatWebSocketClient.Listener() {

            @Override
            public void onConnected() {
                Platform.runLater(() -> {
                    chatStatus.setText("Connected");

                    if (selectedConversation != null && historyLoaded) {
                        joinSelectedConversation();
                    }
                });
            }

            @Override
            public void onJoined(int conversationId) {
                Platform.runLater(() -> {
                    if (selectedConversation != null
                            && selectedConversation.getId() == conversationId) {
                        chatStatus.setText("Connected");
                    }
                });
            }

            @Override
            public void onNewMessage(JsonObject message) {
                Platform.runLater(() -> handleIncomingMessage(message));
            }

            @Override
            public void onError(String error) {
                Platform.runLater(() -> {
                    chatStatus.setText("Connection error");
                    System.err.println("Chat WebSocket: " + error);
                });
            }

            @Override
            public void onDisconnected(String reason) {
                Platform.runLater(() -> {
                    chatStatus.setText("Disconnected");
                    System.out.println("Chat disconnected: " + reason);
                });
            }
        },
                connectionManager
        );

        webSocketClient.connect();
    }

    private void joinSelectedConversation() {

        if (selectedConversation == null || !webSocketClient.isOpen()) {
            return;
        }
        webSocketClient.joinConversation(
                selectedConversation.getId(),
                CurrentUser.getId()
        );
    }

    private void loadConversations() {

        conversationList.getChildren().clear();
        Label loadingLabel = new Label("Loading conversations...");
        loadingLabel.getStyleClass().add("conv-preview");

        conversationList.getChildren().add(loadingLabel);

        int userId = CurrentUser.getId();

        Task<List<ChatConversation>> task = new Task<>() {
            @Override
            protected List<ChatConversation> call() throws IOException {
                return chatRepository.getConversations(userId);
            }
        };

        task.setOnSucceeded(event -> {
            allConversations = task.getValue() == null
                    ? new ArrayList<>()
                    : task.getValue();
            renderConversations();

            for (ChatConversation conversation : allConversations) {
                if (conversation.getId().equals(conversationToOpen)) {
                    conversationToOpen = null;
                    selectConversation(conversation);
                    break;
                }
            }
        });
        task.setOnFailed(event -> {
            conversationList.getChildren().clear();
            Label errorLabel = new Label(
                    "Could not load conversations."
            );
            errorLabel.getStyleClass().add("conv-preview");
            conversationList.getChildren().add(errorLabel);
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void showAllConversations() {
        activeFilter = "ALL";
        updateFilterStyles();
        renderConversations();
    }

    @FXML
    private void showPrivateConversations() {
        activeFilter = "PRIVATE";
        updateFilterStyles();
        renderConversations();
    }

    @FXML
    private void showSecretConversations() {
        activeFilter = "SECRET";
        updateFilterStyles();
        renderConversations();
    }

    private void updateFilterStyles() {

        allFilterButton.getStyleClass().remove("filter-active");
        privateFilterButton.getStyleClass().remove("filter-active");
        secretFilterButton.getStyleClass().remove("filter-active");

        switch (activeFilter) {
            case "ALL":
                allFilterButton.getStyleClass().add("filter-active");
                break;
            case "PRIVATE":
                privateFilterButton.getStyleClass().add("filter-active");
                break;
            case "SECRET":
                secretFilterButton.getStyleClass().add("filter-active");
                break;
        }
    }

    private void renderConversations() {
        conversationList.getChildren().clear();
        List<ChatConversation> filtered = new ArrayList<>();
        for (ChatConversation conversation : allConversations) {
            if ("PRIVATE".equals(activeFilter)
                    && !conversation.isPrivate()) {
                continue;
            }
            if ("SECRET".equals(activeFilter)
                    && !conversation.isSecret()) {
                continue;
            }
            filtered.add(conversation);
        }

        if (filtered.isEmpty()) {
            Label emptyLabel = new Label("No conversations found.");
            emptyLabel.getStyleClass().add("conv-preview");

            conversationList.getChildren().add(emptyLabel);
            return;
        }

        for (ChatConversation conversation : filtered) {
            conversationList.getChildren().add(
                    createConversationItem(conversation)
            );
        }
    }

    private String getConversationTitle(ChatConversation conversation) {
        if (conversation.getName() != null && !conversation.getName().isBlank()) {
            return conversation.getName();
        }
        return conversation.isSecret()
                ? "Secret chat #" + conversation.getId()
                : "Private conversation #" + conversation.getId();
    }

    private HBox createConversationItem(ChatConversation conversation) {

        boolean isSecret = conversation.isSecret();
        StackPane avatar = new StackPane();
        avatar.getStyleClass().add("conv-avatar");
        avatar.setMinSize(60, 60);
        avatar.setMaxSize(60, 60);

        Label avatarLabel = new Label(isSecret ? "🤫" : "💬");

        if (isSecret) {
            avatarLabel.setStyle("-fx-font-size: 28px;");
        } else {
            avatarLabel.getStyleClass().add("conv-initials");
        }

        avatar.getChildren().add(avatarLabel);
        String title = getConversationTitle(conversation);

        Label nameLabel = new Label(title);
        nameLabel.getStyleClass().add("conv-name");

        Label previewLabel = new Label(
                isSecret
                        ? "Wishlist contribution chat"
                        : "Private conversation"
        );

        previewLabel.getStyleClass().add("conv-preview");
        VBox details = new VBox(4, nameLabel, previewLabel);
        HBox item = new HBox(16, avatar, details);

        item.setAlignment(Pos.CENTER_LEFT);
        item.setPadding(new Insets(14, 16, 14, 16));
        item.getStyleClass().add("conv-item");
        item.setMaxWidth(Double.MAX_VALUE);

        if (selectedConversation != null
                && selectedConversation.getId().equals(conversation.getId())) {
            item.getStyleClass().add("conv-selected");
        }

        item.setOnMouseClicked(event -> selectConversation(conversation));
        item.setOnMouseEntered(event -> {
            if (selectedConversation == null
                    || !selectedConversation.getId().equals(conversation.getId())) {
                item.setOpacity(0.8);
            }
        });

        item.setOnMouseExited(event -> item.setOpacity(1));
        return item;
    }

    private void selectConversation(ChatConversation conversation) {

        selectedConversation = conversation;
        historyLoaded = false;
        displayedMessageIds.clear();
        messagesContainer.getChildren().clear();

        showChat();

        chatName.setText(getConversationTitle(conversation));

        chatSubtitle.setText(
                conversation.isSecret()
                        ? "Wishlist contribution chat"
                        : "Private conversation"
        );

        chatStatus.setText("Loading messages...");
        renderConversations();
        loadMessages(conversation);
    }

    private void loadMessages(ChatConversation conversation) {

        int conversationId = conversation.getId();
        int userId = CurrentUser.getId();

        Task<List<ChatMessage>> task = new Task<>() {
            @Override
            protected List<ChatMessage> call() throws IOException {
                return chatRepository.getMessages(
                        conversationId,
                        userId,
                        50,
                        0
                );
            }
        };

        task.setOnSucceeded(event -> {
            if (selectedConversation == null
                    || !selectedConversation.getId().equals(conversationId)) {
                return;
            }

            messagesContainer.getChildren().clear();
            displayedMessageIds.clear();

            List<ChatMessage> messages = task.getValue();
            if (messages != null) {
                java.util.Collections.reverse(messages);
                for (ChatMessage message : messages) {
                    displayMessage(
                            message.getId(),
                            message.getSenderId(),
                            message.getContent()
                    );
                }
            }

            historyLoaded = true;

            if (webSocketClient.isOpen()) {
                joinSelectedConversation();
            } else {
                chatStatus.setText("Connecting...");
            }
        });

        task.setOnFailed(event -> {
            if (selectedConversation == null
                    || !selectedConversation.getId().equals(conversationId)) {
                return;
            }
            chatStatus.setText("Could not load messages");
            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void sendMessage() {
        if (selectedConversation == null) {
            return;
        }
        String content = messageInput.getText();
        if (content == null || content.isBlank()) {
            return;
        }
        if (!webSocketClient.isOpen()) {
            chatStatus.setText("Not connected");
            return;
        }
        webSocketClient.sendChatMessage(content);
        messageInput.clear();
    }

    private void handleIncomingMessage(JsonObject message) {

        if (selectedConversation == null) {
            return;
        }
        int conversationId = message.get("conversationId").getAsInt();
        if (!selectedConversation.getId().equals(conversationId)) {
            return;
        }

        Integer messageId = message.has("id")
                ? message.get("id").getAsInt()
                : null;

        int senderId = message.get("senderId").getAsInt();
        String content = message.get("content").getAsString();
        displayMessage(messageId, senderId, content);
    }

    private void displayMessage(
            Integer messageId,
            int senderId,
            String content
    ) {

        if (messageId != null && !displayedMessageIds.add(messageId)) {
            return;
        }

        boolean sentByCurrentUser = senderId == CurrentUser.getId();
        Label messageLabel = new Label(content);
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(480);
        messageLabel.getStyleClass().add("bubble");
        HBox messageRow = new HBox(messageLabel);
        if (sentByCurrentUser) {
            messageLabel.getStyleClass().add("bubble-sent");
            messageRow.setAlignment(Pos.CENTER_RIGHT);
        } else {
            messageLabel.getStyleClass().add("bubble-received");
            messageRow.setAlignment(Pos.CENTER_LEFT);
        }
        messagesContainer.getChildren().add(messageRow);
        Platform.runLater(() -> messagesScroll.setVvalue(1.0));
    }

    @FXML
    private void goHome() {
        navigator.navigateTo(NavigationRoutes.HomePage);
    }

    @FXML
    private void goProfile() {
        navigator.navigateTo(NavigationRoutes.ProfilePage);
    }

    @FXML
    private void goNotifications() {
        navigator.navigateTo(NavigationRoutes.NotificationPage);
    }
}