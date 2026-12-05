package com.teamc.iwish.client;

import com.teamc.iwish.client.data.remote.AuthRepositoryImpl;
import com.teamc.iwish.client.domain.repository.AuthRepository;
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
    
    @Override
    public void start(Stage stage) throws IOException {
        authRepo = new AuthRepositoryImpl();
        
        Scene scene = new Scene(new StackPane(), 1024, 800);
        
        navigationManager = new NavigationManager(scene, authRepo);
        stage.setScene(scene);
        navigationManager.navigateTo(NavigationRoutes.login);

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }

}