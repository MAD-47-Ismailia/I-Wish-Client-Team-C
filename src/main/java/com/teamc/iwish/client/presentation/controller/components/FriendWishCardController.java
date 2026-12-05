/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.components;

import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;

/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class FriendWishCardController implements Initializable {


    @FXML
    private Label initialsLabel;
    @FXML
    private ImageView friendImageView;
    @FXML
    private Label friendNameLabel;
    @FXML
    private Label addedLabel;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label itemPlaceholder;
    @FXML
    private ImageView itemImageView;
    @FXML
    private Label priceLabel;
    @FXML
    private Label itemNameLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label raisedLabel;
    @FXML
    private Label leftLabel;
     private AuthRepository authRepo;
        private Navigator navigator;
    /**
     * Initializes the controller class.
     */
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    public FriendWishCardController(AuthRepository authRepository,Navigator navigator) {
            this.authRepo = authRepository;
            this.navigator=navigator;
            
        }
    @FXML
    private void onSecretChat(ActionEvent event) {
    }

    @FXML
    private void onChipIn(ActionEvent event) {
    }

}
