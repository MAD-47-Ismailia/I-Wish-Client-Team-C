/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.presentation.navigation;

import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.presentation.controller.LoginScreenController;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

/**
 *
 * @author youssefmohamed
 */
public class NavigationManager implements Navigator {

    private final Scene scene;
    private final AuthRepository authRepository;
    
    public NavigationManager(Scene scene, AuthRepository authRepository) {
        this.scene = scene;
        this.authRepository = authRepository;
    }
    
    @Override
    public void navigateTo(String screen) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/teamc/iwish/client/" + screen + ".fxml")
            );
            
            loader.setControllerFactory(controllerClass -> {
                if (controllerClass == LoginScreenController.class) {
                    return new LoginScreenController(authRepository);
                }

                try {
                    return controllerClass.getDeclaredConstructor().newInstance();
                } catch (Exception e) {
                    throw new RuntimeException("Failed to create controller: " + controllerClass.getName(), e);
                }
            
            });
            
            Parent root = loader.load();
            scene.setRoot(root);
            
        } catch (IOException e) {
            System.out.println("Failed to navigate to: " + screen);
        }
    }
    
}
