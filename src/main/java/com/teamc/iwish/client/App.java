package com.teamc.iwish.client;

import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.AuthRepositoryImpl;
import com.teamc.iwish.client.data.remote.ChatRepositoryImpl;
import com.teamc.iwish.client.data.remote.NotificationRepositoryImpl;
import com.teamc.iwish.client.data.remote.WishListRepositoryImpl;
import com.teamc.iwish.client.data.remote.clients.ChatWebSocketClient;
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
        ApiClient apiClient = new ApiClient();
//        ChatWebSocketClient webSocketClient = new ChatWebSocketClient();
        try {
            authRepo = new AuthRepositoryImpl(apiClient);
        } catch (AuthException ex) {
            System.getLogger(App.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
        }
        wishListRepository = new WishListRepositoryImpl();
        Scene scene = new Scene(new StackPane(), 1024, 800);
        
        NotificationRepository notificationRepository = new NotificationRepositoryImpl(apiClient);
        ChatRepository chatRepository = new ChatRepositoryImpl(apiClient);
        navigationManager = new NavigationManager(scene, authRepo, wishListRepository, notificationRepository, chatRepository);
        stage.setScene(scene);

       navigationManager.navigateTo(NavigationRoutes.ChatPage);


       navigationManager.navigateTo(NavigationRoutes.Signup);


        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}