package com.teamc.iwish.client.presentation.controller.friends;

import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.FriendRepositoryImpl;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.data.remote.JsonUtil;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.entity.User;
import com.teamc.iwish.client.domain.repository.FriendRepository;
import com.teamc.iwish.client.presentation.controller.components.AppDialog;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class MyFriendsController {

    @FXML private Label titleLabel;
    @FXML private GridPane friendsGrid;
    @FXML private VBox emptyState;

    private static final String[] AVATAR_COLORS =
            {"avatar-pink", "avatar-amber", "avatar-green", "avatar-blue", "avatar-purple"};

private final ApiClient apiClient = new ApiClient(new ConnectionManager());
private final Navigator navigator;
    private final FriendRepository friendRepository = new FriendRepositoryImpl();

    public MyFriendsController() { this(null); }

    public MyFriendsController(Navigator navigator) { this.navigator = navigator; }

    @FXML
    private void initialize() {
        loadFriends();
    }

    private void loadFriends() {
        int userId = CurrentUser.getId();
        if (userId <= 0) {
            showFriends(List.of());
            return;
        }
        Thread thread = new Thread(() -> {
            ApiResponse response = apiClient.get("/friends?userId=" + userId);
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    showFriends(JsonUtil.toList(response.getBody(), User.class));
                } else {
                    String text = response.getError() == null ? "Please try again." : response.getError();
                    AppDialog.notice(titleLabel.getScene().getWindow(), "😕", "Something went wrong", text);
                }
            });
        });
        thread.setDaemon(true);
        thread.start();
    }

    private void showFriends(List<User> friends) {
        friendsGrid.getChildren().clear();
        for (int i = 0; i < friends.size(); i++) {
            friendsGrid.add(createCard(friends.get(i), i), i % 3, i / 3);   // 3 columns
        }
        boolean none = friends.isEmpty();
        friendsGrid.setVisible(!none);
        friendsGrid.setManaged(!none);
        emptyState.setVisible(none);
        emptyState.setManaged(none);
        titleLabel.setText("My Friends (" + friends.size() + ")");
    }

    private HBox createCard(User friend, int index) {
        Label avatar = new Label(initials(friend.getFullName()));
        avatar.getStyleClass().addAll("profile-avatar", AVATAR_COLORS[index % AVATAR_COLORS.length]);
        avatar.setMinSize(56, 56);
        avatar.setPrefSize(56, 56);
        avatar.setMaxSize(56, 56);
        avatar.setAlignment(Pos.CENTER);
        avatar.setStyle("-fx-font-size: 20px;");

        Label name = new Label(friend.getFullName());
        name.getStyleClass().add("panel-title");
        Label handle = new Label(friend.getUsername() == null ? "no username yet" : "@" + friend.getUsername());
        handle.getStyleClass().add("panel-text");
        VBox who = new VBox(2, name, handle);
        who.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(who, Priority.ALWAYS);

        HBox top = new HBox(12, avatar, who);
        top.setAlignment(Pos.CENTER_LEFT);

        Button viewWishlist = button("View Wishlist", "add-btn");
        viewWishlist.setOnAction(e -> {
           FriendWishlistController.setSelectedFriend(friend);
              go(NavigationRoutes.FriendWishlist);
                    });

        Button remove = button("Remove", "remove-btn");
        remove.getStyleClass().add("friend-remove");
        remove.setOnAction(e -> confirmRemove(friend));
        
        HBox buttons = new HBox(8, viewWishlist, remove);
        VBox inner = new VBox(14, top, buttons);
        inner.setPadding(new Insets(16));
        inner.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(inner, Priority.ALWAYS);

        HBox card = new HBox(inner);
        card.getStyleClass().add("wish-item");
        card.getStyleClass().addAll("friend-card", "tint-" + AVATAR_COLORS[index % AVATAR_COLORS.length].substring(7));
        card.setMaxWidth(Double.MAX_VALUE);
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }
    
            private void confirmRemove(User friend) {
        boolean yes = AppDialog.confirm(
                friendsGrid.getScene().getWindow(),
                "💔",
                "Remove " + friend.getFullName() + "?",
                "You won't see each other's wishes. You can add them again anytime.",
                "Cancel",
                "Remove friend",
                false);
        if (!yes) return;

        int userId = CurrentUser.getId();
        Thread thread = new Thread(() -> {
            try {
                friendRepository.removeFriend(userId, friend.getId());
                Platform.runLater(() -> {
                    loadFriends();
                    AppDialog.notice(friendsGrid.getScene().getWindow(), "👋", "Friend removed",
                            friend.getFullName() + " is no longer in your friends list.");
                });
            } catch (RuntimeException ex) {
                String text = ex.getMessage() == null ? "Please try again." : ex.getMessage();
                Platform.runLater(() -> AppDialog.notice(
                        friendsGrid.getScene().getWindow(), "😕", "Something went wrong", text));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private Button button(String text, String style) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        button.setPrefHeight(38);
        button.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        button.setDisable(false);          
        return button;
    }

    private String initials(String text) {
        if (text == null || text.isBlank()) return "?";
        String clean = text.trim();
        String[] parts = clean.split("\\s+");
        String result = parts.length > 1
                ? parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)
                : clean.substring(0, Math.min(2, clean.length()));
        return result.toUpperCase();
    }

    @FXML private void goHome()          { go(NavigationRoutes.HomePage); }
    @FXML private void goFriends()       { go(NavigationRoutes.FriendsPage); }
    @FXML private void goChat()          { go(NavigationRoutes.ChatPage); }
    @FXML private void goNotifications() { go(NavigationRoutes.NotificationPage); }
    @FXML private void goProfile()       { go(NavigationRoutes.MyProfile); }

    private void go(String route) {
        if (navigator != null) navigator.navigateTo(route);
    }
}