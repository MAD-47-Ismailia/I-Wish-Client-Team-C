/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author compumart stores
 */
package com.teamc.iwish.client.presentation.controller.friends;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.domain.entity.ChatConversation;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.entity.User;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import com.teamc.iwish.client.domain.repository.ContributionRepository;
import com.teamc.iwish.client.presentation.controller.chat.ChatController;
import com.teamc.iwish.client.presentation.controller.components.FriendWishCardController;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.io.IOException;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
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
    private final ChatRepository chatRepository;
    private final ContributionRepository contributionRepository;
    private final ApiClient apiClient = new ApiClient(new ConnectionManager());

    public FriendWishlistController(Navigator navigator,
                                ChatRepository chatRepository,
                                ContributionRepository contributionRepository) {
    this.navigator = navigator;
    this.chatRepository = chatRepository;
    this.contributionRepository = contributionRepository;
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
        for (JsonElement element : wishes) {
            try {
                // 3 cards per row: column = remainder, row = division
                wishGrid.add(createCard(element.getAsJsonObject()), index % 3, index / 3);
                index++;
            } catch (IOException ex) {
                ex.printStackTrace(); // one broken card does not stop the others
            }
        }
        if (index == 0) {
            showMessage("No wishes yet", firstName + " hasn't added anything to the wishlist.");
        }
    }

    // Builds one card from the shared FriendWishCard.fxml
    private Parent createCard(JsonObject wish) throws IOException {
        // The card needs these keys. This page already knows the owner (the friend).
        wish.addProperty("owner_name", selectedFriend.getFullName());
        wish.addProperty("owner_id", selectedFriend.getId());
        wish.addProperty("product_id", wish.get("id").getAsInt());

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/teamc/iwish/client/components/FriendWishCard.fxml")
        );
        Parent card = loader.load();

        FriendWishCardController controller = loader.getController();
        controller.setWish(wish, chatRepository, navigator, contributionRepository);
        javafx.scene.Node added = card.lookup("#addedLabel");
        if (added != null) { added.setVisible(false); added.setManaged(false); }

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
    @FXML
    private void onChat(ActionEvent event) {
     if (selectedFriend == null) {
            return;
        }
    Button button = (Button) event.getSource();
    button.setDisable(true);

    int friendId = selectedFriend.getId();
    int userId = CurrentUser.getId();

    Task<ChatConversation> task = new Task<>() {
        @Override
        protected ChatConversation call() throws Exception {
            return chatRepository.createPrivateChat(userId, friendId, userId);
        }
    };

    task.setOnSucceeded(e -> {
        ChatController.openOnLoad(task.getValue().getId());
        navigator.navigateTo(NavigationRoutes.ChatPage);
    });

    task.setOnFailed(e -> {
        button.setDisable(false);
        task.getException().printStackTrace();
    });

    Thread thread = new Thread(task);
    thread.setDaemon(true);
    thread.start();
}

    @FXML private void goHome() { go(NavigationRoutes.HomePage); }
    @FXML private void goFriends() { go(NavigationRoutes.FriendsPage); }
    @FXML private void goMyFriends() { go(NavigationRoutes.MyFriendsPage); }
    @FXML private void goChat() { go(NavigationRoutes.ChatPage); }
    @FXML private void goNotifications() { go(NavigationRoutes.NotificationPage); }
    @FXML private void goProfile() { go(NavigationRoutes.MyProfile); }

    private void go(String route) {
        if (navigator != null) {
            navigator.navigateTo(route);
        }
    }
}