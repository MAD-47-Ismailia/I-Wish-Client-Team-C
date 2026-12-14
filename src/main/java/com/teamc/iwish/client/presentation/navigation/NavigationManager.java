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
import com.teamc.iwish.client.presentation.controller.FriendsController;
import com.teamc.iwish.client.presentation.controller.auth.LoginScreenController;
import com.teamc.iwish.client.presentation.controller.NotificationController;
import com.teamc.iwish.client.presentation.controller.ProfileController;
import com.teamc.iwish.client.presentation.controller.home.HomeController;
import com.teamc.iwish.client.presentation.controller.wishlist.MainController;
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
    private final WishListRepository wishListRepository;
    private final NotificationRepository notificationRepository;
    private final ChatRepository chatRepository;

    public NavigationManager(
            Scene scene,
            AuthRepository authRepository,
            WishListRepository wishListRepository,
            NotificationRepository notificationRepository,
            ChatRepository chatRepository
    ) {
        
        this.scene = scene;
        this.authRepository = authRepository;
        this.wishListRepository = wishListRepository;
        this.notificationRepository = notificationRepository;
        this.chatRepository = chatRepository;
    }

    @Override
    public void navigateTo(String screen) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/teamc/iwish/client/" + screen + ".fxml")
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
                if(controllerClass == HomeController.class) {
                    return new HomeController(wishListRepository, this);
                }
                if (controllerClass == ChatController.class) {
                    return new ChatController(this, chatRepository);
                }
                if (controllerClass == NotificationController.class) {
                    return new NotificationController(this, notificationRepository);
                }
                if (controllerClass == ProfileController.class) {
                    return new ProfileController(this);
                }
                if (controllerClass == FriendsController.class) {
                    return new FriendsController(this);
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
              e.printStackTrace();
        }
    }
}