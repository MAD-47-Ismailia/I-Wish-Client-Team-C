/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.home;

import com.teamc.iwish.client.domain.repository.ContributionRepository;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import com.teamc.iwish.client.presentation.controller.components.FriendWishCardController;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;

public class HomeController implements Initializable {

    private final WishListRepository wishListRepository;
    private final ContributionRepository contributionRepository;
    private final Navigator navigator;
    private final ChatRepository chatRepository;
    private final ApiClient apiClient;

    @FXML
    private FlowPane cardsPane;

    public HomeController(
            WishListRepository wishListRepository,
            ContributionRepository contributionRepository,
            Navigator navigator,
            ChatRepository chatRepository,
            ApiClient apiClient
    ) {
        this.wishListRepository = wishListRepository;
        this.contributionRepository = contributionRepository;
        this.navigator = navigator;
        this.chatRepository = chatRepository;
        this.apiClient = apiClient;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cardsPane.getChildren().setAll(new Label("Loading..."));

        String path = "/friends/wishes?userId=" + CurrentUser.getId();

        Thread thread = new Thread(() -> {
            ApiResponse response = apiClient.get(path);

            Platform.runLater(() -> showWishes(response));
        });

        thread.setDaemon(true);
        thread.start();
    }

    private void showWishes(ApiResponse response) {

        if (!response.isSuccess()) {
            System.out.println("Wishes failed: " + response.getBody());

            cardsPane.getChildren().setAll(
                    new Label("Could not load wishes. Is the server running?")
            );
            return;
        }

        try {
            JsonArray wishes = JsonParser
                    .parseString(response.getBody())
                    .getAsJsonArray();

            cardsPane.getChildren().clear();

            for (JsonElement wish : wishes) {

                FXMLLoader loader = new FXMLLoader(
                        getClass().getResource(
                                "/com/teamc/iwish/client/components/FriendWishCard.fxml"
                        )
                );

                Parent card = loader.load();

                FriendWishCardController controller =
                        loader.getController();

                controller.setWish(
                        wish.getAsJsonObject(),
                        chatRepository,
                        navigator,
                        contributionRepository
                );

                cardsPane.getChildren().add(card);
            }

            if (wishes.isEmpty()) {
                cardsPane.getChildren().add(
                        new Label("No fresh wishes yet ✨")
                );
            }

        } catch (IOException | RuntimeException ex) {
            ex.printStackTrace();

            cardsPane.getChildren().setAll(
                    new Label("Could not show wishes.")
            );
        }
    }

    @FXML
    private void goHome() {
        navigator.navigateTo(NavigationRoutes.HomePage);
    }

    @FXML
    private void goChat() {
        navigator.navigateTo(NavigationRoutes.ChatPage);
    }

    @FXML
    private void goNotifications() {
        navigator.navigateTo(NavigationRoutes.NotificationPage);
    }

    @FXML
    private void goProfile() {
        navigator.navigateTo(NavigationRoutes.ProfilePage);
    }

    @FXML
    private void goFriends() {
        navigator.navigateTo("friends/Friends");
    }
}