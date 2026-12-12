/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller;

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
public class ChatController implements Initializable {

    private final Navigator navigator;

    public ChatController(Navigator navigator) {
        this.navigator = navigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    @FXML
    private void goHome() {
        navigator.navigateTo(NavigationRoutes.HomePage);
    }

    @FXML
    private void goProfile() {
       
    }
    @FXML
    private void goNotifications() {
        navigator.navigateTo(NavigationRoutes.NotificationPage);
    }
}