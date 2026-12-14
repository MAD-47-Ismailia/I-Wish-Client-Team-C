/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.home;

import com.teamc.iwish.client.domain.repository.ContributionRepository;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;


/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class HomeController implements Initializable {
    
    private WishListRepository wishListRepository;
    private final ContributionRepository contributionRepository;
    private Navigator navigator;

    /**
     * Initializes the controller class.
     */
    public HomeController(
        WishListRepository wishListRepository,
        ContributionRepository contributionRepository,
        Navigator navigator
    ) {
        this.wishListRepository = wishListRepository;
        this.contributionRepository = contributionRepository;
        this.navigator = navigator;
    }
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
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
        navigator.navigateTo("profile/Profile");
    }
    @FXML
    private void goFriends() {
    navigator.navigateTo("friends/Friends");
}
    
}
