/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.presentation.navigation;

import com.teamc.iwish.client.presentation.controller.auth.SignupScreenController;
import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import com.teamc.iwish.client.domain.repository.NotificationRepository;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import com.teamc.iwish.client.presentation.controller.ChatController;
import com.teamc.iwish.client.presentation.controller.FriendWishlistController;
import com.teamc.iwish.client.presentation.controller.FriendsController;
import com.teamc.iwish.client.presentation.controller.MyFriendsController;
import com.teamc.iwish.client.presentation.controller.auth.LoginScreenController;
import com.teamc.iwish.client.presentation.controller.NotificationController;
import com.teamc.iwish.client.presentation.controller.ProfileController;
import com.teamc.iwish.client.presentation.controller.home.HomeController;
import com.teamc.iwish.client.presentation.controller.wishlist.MainController;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.domain.repository.ContributionRepository;
import javafx.application.Platform;
import java.util.function.Consumer;
import javafx.concurrent.Task;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;

/**
 *
 * @author youssefmohamed
 */
public class NavigationManager implements Navigator {

    private final Scene scene;

    private final AuthRepository authRepository;
    private final WishListRepository wishListRepository;
    private final NotificationRepository notificationRepository;
    private final ChatRepository chatRepository;
    private final ContributionRepository contributionRepository;
    
    private final ConnectionManager connectionManager;
    private final ApiClient apiClient;

    private final StackPane appRoot = new StackPane();
    private final StackPane contentContainer = new StackPane();

    private StackPane connectionOverlay;
    private Button retryButton;
    private Label retryStatus;

    private final Consumer<Boolean> connectionListener;

    public NavigationManager(
            Scene scene,
            AuthRepository authRepository,
            WishListRepository wishListRepository,
            NotificationRepository notificationRepository,
            ChatRepository chatRepository,
            ContributionRepository contributionRepository,
            ConnectionManager connectionManager,
            ApiClient apiClient
    ) {
        this.scene = scene;
        this.authRepository = authRepository;
        this.wishListRepository = wishListRepository;
        this.notificationRepository = notificationRepository;
        this.chatRepository = chatRepository;
        this.contributionRepository = contributionRepository;
        this.connectionManager = connectionManager;
        this.apiClient = apiClient;

        createConnectionOverlay();
        initializeApplicationRoot();

        connectionListener = disconnected ->
                Platform.runLater(() -> {
                    connectionOverlay.setVisible(disconnected);
                    connectionOverlay.setManaged(disconnected);

                    if (!disconnected) {
                        retryStatus.setText("");
                        retryButton.setDisable(false);
                        retryButton.setText("Try Again");
                    }
                });

        connectionManager.addListener(connectionListener);
    }

    @Override
    public void navigateTo(String screen) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/teamc/iwish/client/" + screen + ".fxml"
                    )
            );

            loader.setControllerFactory(controllerClass -> {

                if (controllerClass == LoginScreenController.class) {
                    return new LoginScreenController(authRepository, this);
                }
                if (controllerClass == MainController.class) {
                   return new MainController(this, wishListRepository);
                }
                if(controllerClass == SignupScreenController.class) {
                    return new SignupScreenController(authRepository, this);
                }
                if (controllerClass == HomeController.class) {
                    return new HomeController(
                            wishListRepository,
                            contributionRepository,
                            this,
                            chatRepository,
                            apiClient
                    );
                }
                if (controllerClass == ChatController.class) {
                    return new ChatController(this, chatRepository, connectionManager);
                }
                if (controllerClass == NotificationController.class) {
                    return new NotificationController(this, notificationRepository);
                }
                if (controllerClass == ProfileController.class) {
                    return new ProfileController(this, wishListRepository);
                }
                if (controllerClass == FriendsController.class) {
                    return new FriendsController(this);
                    }       
                if (controllerClass == MyFriendsController.class) {
                        return new MyFriendsController(this);
                    }
                if (controllerClass == FriendWishlistController.class) {
                    return new FriendWishlistController(this, chatRepository, contributionRepository);
                        }
                try {
                    return controllerClass.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    throw new RuntimeException("Failed to create controller: " + controllerClass.getName(), e);
                }    
            });
            
            Parent root = loader.load();
            contentContainer.getChildren().setAll(root);

        } catch (IOException e) {
            System.err.println("Failed to navigate to: " + screen);
            e.printStackTrace();
        }
    }

    private void initializeApplicationRoot() {

        String stylesheet = getClass()
                .getResource("/com/teamc/iwish/client/styles.css")
                .toExternalForm();

        if (!appRoot.getStylesheets().contains(stylesheet)) {
            appRoot.getStylesheets().add(stylesheet);
        }

        appRoot.getChildren().setAll(
                contentContainer,
                connectionOverlay
        );

        scene.setRoot(appRoot);
    }

    private void createConnectionOverlay() {

        Label icon = new Label("⚠");
        icon.setStyle(
                "-fx-font-size: 38px;"
                + "-fx-text-fill: #D92D20;"
        );

        Label title = new Label("Connection Lost");
        title.setStyle(
                "-fx-font-family: 'Fredoka';"
                + "-fx-font-size: 25px;"
                + "-fx-font-weight: bold;"
                + "-fx-text-fill: #2B1B17;"
        );

        Label description = new Label(
                "Unable to connect to the server.\n"
                + "Please check your connection and try again."
        );

        description.setWrapText(true);
        description.setAlignment(Pos.CENTER);
        description.setStyle(
                "-fx-font-size: 14px;"
                + "-fx-text-fill: #7A5C52;"
                + "-fx-text-alignment: center;"
        );

        retryStatus = new Label();
        retryStatus.setStyle(
                "-fx-font-size: 12px;"
                + "-fx-text-fill: #7A5C52;"
        );

        retryButton = new Button("Try Again");
        retryButton.getStyleClass().add("btn-primary");
        retryButton.setMaxWidth(Double.MAX_VALUE);
        retryButton.setPrefHeight(46);
        retryButton.setOnAction(event -> retryConnection());

        VBox dialog = new VBox(
                16,
                icon,
                title,
                description,
                retryStatus,
                retryButton
        );

        dialog.getStyleClass().add("connection-dialog");
        dialog.setAlignment(Pos.CENTER);
        dialog.setPrefWidth(390);
        dialog.setMaxWidth(390);
        dialog.setMaxHeight(VBox.USE_PREF_SIZE);

        StackPane dimBackground = new StackPane();
        dimBackground.getStyleClass().add("connection-dim-background");
        dimBackground.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );

        dimBackground.setOnMouseClicked(event -> event.consume());

        connectionOverlay = new StackPane(
                dimBackground,
                dialog
        );

        connectionOverlay.setAlignment(Pos.CENTER);
        connectionOverlay.setPickOnBounds(true);
        connectionOverlay.setVisible(false);
        connectionOverlay.setManaged(false);
        connectionOverlay.setMaxSize(
                Double.MAX_VALUE,
                Double.MAX_VALUE
        );
    }

    private void retryConnection() {

        retryButton.setDisable(true);
        retryButton.setText("Connecting...");
        retryStatus.setText("Checking server connection...");

        Task<ApiResponse> task = new Task<>() {

            @Override
            protected ApiResponse call() {
                return apiClient.get("/");
            }
        };

        task.setOnSucceeded(event -> {

            retryButton.setDisable(false);
            retryButton.setText("Try Again");

            if (connectionManager.isDisconnected()) {
                retryStatus.setText(
                        "Still unable to connect. Please try again."
                );
            }
        });

        task.setOnFailed(event -> {

            retryButton.setDisable(false);
            retryButton.setText("Try Again");

            retryStatus.setText(
                    "Connection attempt failed."
            );

            task.getException().printStackTrace();
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }
}
