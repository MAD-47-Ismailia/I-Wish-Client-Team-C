package com.teamc.iwish.client;

import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.AuthRepositoryImpl;
import com.teamc.iwish.client.data.remote.ChatRepositoryImpl;
import com.teamc.iwish.client.data.remote.ContributionRepositoryImpl;
import com.teamc.iwish.client.data.remote.NotificationRepositoryImpl;
import com.teamc.iwish.client.data.remote.WishListRepositoryImpl;
import com.teamc.iwish.client.domain.repository.ContributionRepository;
import com.teamc.iwish.client.domain.Exceptions.AuthException;
import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import com.teamc.iwish.client.domain.repository.NotificationRepository;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import com.teamc.iwish.client.presentation.navigation.NavigationManager;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import javafx.scene.layout.StackPane;

/**
 * JavaFX App
 */
public class App extends Application {
    
    private AuthRepository authRepo;
    private NavigationManager navigationManager;
    private WishListRepository wishListRepository;
    
    @Override
    public void start(Stage stage) throws IOException {
        ConnectionManager connectionManager = new ConnectionManager();
        ApiClient apiClient = new ApiClient(connectionManager);


        try {
            authRepo = new AuthRepositoryImpl(apiClient);
        } catch (AuthException ex) {
            System.getLogger(App.class.getName()).log(
                    System.Logger.Level.ERROR,
                    "Failed to initialize authentication repository.",
                    ex
            );
            return;
        }

        wishListRepository = new WishListRepositoryImpl(new ApiClient(new ConnectionManager()));

        NotificationRepository notificationRepository =
                new NotificationRepositoryImpl(apiClient);

        ChatRepository chatRepository =
                new ChatRepositoryImpl(apiClient, connectionManager);

        ContributionRepository contributionRepository =
                new ContributionRepositoryImpl(apiClient);
        
        Scene scene = new Scene(new StackPane(), 1024, 800);

        navigationManager = new NavigationManager(
                scene,
                authRepo,
                wishListRepository,
                notificationRepository,
                chatRepository,
                contributionRepository,
                connectionManager,
                apiClient
        );

        stage.setTitle("i-Wish");
        stage.setScene(scene);

       navigationManager.navigateTo(NavigationRoutes.Signup);

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}
