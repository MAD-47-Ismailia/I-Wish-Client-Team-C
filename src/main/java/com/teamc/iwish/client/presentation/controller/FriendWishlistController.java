/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author compumart stores
 */
package com.teamc.iwish.client.presentation.controller;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.domain.entity.User;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class FriendWishlistController {

    // The friend that was clicked on My Friends
    private static User selectedFriend;

    public static void setSelectedFriend(User friend) {
        selectedFriend = friend;
    }

    @FXML private Label avatarLabel;
    @FXML private Label nameLabel;
    @FXML private Label usernameLabel;
    @FXML private Label wishlistTitle;
    @FXML private GridPane wishGrid;
    @FXML private VBox emptyState;
    @FXML private Label emptyTitle;
    @FXML private Label emptyText;

    private final Navigator navigator;
    private final ApiClient apiClient = new ApiClient(new ConnectionManager());

    public FriendWishlistController(Navigator navigator) {
        this.navigator = navigator;
    }

    // JavaFX calls this after the FXML is loaded
    @FXML
    private void initialize() {
        if (selectedFriend == null) {
            showMessage("No friend selected", "Go back and choose a friend.");
            return;
        }
        String fullName = selectedFriend.getFullName();
        String username = selectedFriend.getUsername();

        nameLabel.setText(fullName);
        usernameLabel.setText(username == null ? "no username yet" : "@" + username);
        avatarLabel.setText(initials(fullName));
        wishlistTitle.setText(firstName(fullName) + "'s Wishlist");

        loadWishlist(selectedFriend.getId(), firstName(fullName));
    }

    private void loadWishlist(int friendId, String firstName) {
        // Network call on a background thread, so the window does not freeze
        Thread thread = new Thread(() -> {
            try {
                ApiResponse response = apiClient.get("/wishlist?userId=" + friendId);
                if (!response.isSuccess()) {
                    Platform.runLater(() -> showMessage("Could not load the wishlist",
                            "Server status " + response.getStatusCode()));
                    return;
                }
                Iterable<JsonElement> wishes = JsonParser.parseString(response.getBody()).getAsJsonArray();
                // Screen changes must run on the JavaFX thread
                Platform.runLater(() -> showWishes(wishes, firstName));
            } catch (Exception ex) {
                ex.printStackTrace();
                Platform.runLater(() -> showMessage("Could not load the wishlist",
                        "Check that the server is running."));
            }
        });
        thread.setDaemon(true); // does not keep the app open after closing
        thread.start();
    }

    private void showWishes(Iterable<JsonElement> wishes, String firstName) {
        wishGrid.getChildren().clear();
        int index = 0;
        for (JsonElement wish : wishes) {
            // 3 cards per row: column = remainder, row = division
            wishGrid.add(createCard(wish.getAsJsonObject()), index % 3, index / 3);
            index++;
        }
        if (index == 0) {
            showMessage("No wishes yet", firstName + " hasn't added anything to the wishlist.");
        }
    }

    private VBox createCard(JsonObject wish) {
        double price = number(wish, "price");
        double raised = number(wish, "raised");

        Label emoji = new Label("🎁");
        emoji.getStyleClass().add("gift-emoji");
        StackPane image = new StackPane(emoji);
        image.getStyleClass().add("gift-image");
        image.setMinSize(110, 100);
        image.setPrefSize(110, 100);

        Label name = new Label(wish.get("name").getAsString());
        name.getStyleClass().add("panel-title");
        name.setWrapText(true);

        Label priceLabel = new Label(money(price));
        priceLabel.getStyleClass().add("gift-price");

        ProgressBar progress = new ProgressBar(price > 0 ? Math.min(raised / price, 1) : 0);
        progress.getStyleClass().add("gift-progress");
        progress.setMaxWidth(Double.MAX_VALUE);
        progress.setPrefHeight(8);

        String status;
        if (raised <= 0) {
            status = "Nobody has chipped in yet";
        } else if (raised >= price) {
            status = "Fully funded 🎉";
        } else {
            status = money(raised) + " raised • " + money(price - raised) + " left";
        }
        Label statusLabel = new Label(status);
        statusLabel.getStyleClass().add("panel-text");

        VBox info = new VBox(6, name, priceLabel, progress, statusLabel);
        info.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(info, Priority.ALWAYS);

        HBox top = new HBox(16, image, info);
        top.setAlignment(Pos.CENTER_LEFT);

        Button chipIn = new Button("Chip In For a Gift 🎁");
        chipIn.getStyleClass().add("add-btn");
        chipIn.setMaxWidth(Double.MAX_VALUE);
        chipIn.setPrefHeight(44);
        chipIn.setDisable(true); // next step: connect to the contribution route

        VBox card = new VBox(16, top, chipIn);
        card.getStyleClass().add("wish-item");
        card.setPadding(new Insets(14));
        GridPane.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    // Shows the empty state with the given text
    private void showMessage(String title, String text) {
        emptyTitle.setText(title);
        emptyText.setText(text);
        emptyState.setVisible(true);
        emptyState.setManaged(true);
    }

    private double number(JsonObject wish, String key) {
        JsonElement value = wish.get(key);
        return value == null || value.isJsonNull() ? 0 : value.getAsDouble();
    }

    private String money(double value) {
        return value == Math.floor(value) ? "$" + (long) value : String.format("$%.2f", value);
    }

    private String firstName(String fullName) {
        return fullName.trim().split("\\s+")[0];
    }

    private String initials(String fullName) {
        String[] parts = fullName.trim().split("\\s+");
        String result = parts[0].substring(0, 1);
        if (parts.length > 1) {
            result += parts[parts.length - 1].substring(0, 1);
        }
        return result.toUpperCase();
    }

    @FXML private void goHome() { go(NavigationRoutes.HomePage); }
    @FXML private void goFriends() { go(NavigationRoutes.FriendsPage); }
    @FXML private void goChat() { go(NavigationRoutes.ChatPage); }
    @FXML private void goNotifications() { go(NavigationRoutes.NotificationPage); }
    @FXML private void goProfile() { go(NavigationRoutes.MyProfile); }

    private void go(String route) {
        if (navigator != null) {
            navigator.navigateTo(route);
        }
    }
}