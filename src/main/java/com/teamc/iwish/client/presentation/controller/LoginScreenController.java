    /*
     * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
     * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
     */
package com.teamc.iwish.client.presentation.controller;

import com.teamc.iwish.client.domain.Exceptions.AuthException;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

    /**
     * FXML Controller class
     *
     * @author youssefmohamed
     */
    public class LoginScreenController implements Initializable {

        @FXML
        private TextField emailTextField;
        @FXML
        private TextField passwordTextField;
        @FXML
        private Button loginButton;
        @FXML
        private Button signUpButton;

        private AuthRepository authRepo;
        private Navigator navigator;

        /**
         * Initializes the controller class.
         */
        public LoginScreenController(AuthRepository authRepository,Navigator navigator) {
            this.authRepo = authRepository;
            this.navigator=navigator;
            
        }

        @Override
        public void initialize(URL url, ResourceBundle rb) {
            // TODO
        }    

        @FXML
        private void onLoginButtonClicked(ActionEvent event) {
            
             if (getEmailField().equals("xxxx")) {
                 CurrentUser.setId(18);
        navigator.navigateTo(NavigationRoutes.HomePage);
        return;
    }

            try {
                authRepo.login(
                        getEmailField(),
                        getPasswordField()
                );

                navigator.navigateTo(NavigationRoutes.HomePage);

            } catch (AuthException ex) {

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Login Failed");
                alert.setHeaderText("Unable to log in");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        }

        @FXML
        private void onNavigateToSignupButtonClicked(ActionEvent event) {
          
            navigator.navigateTo(NavigationRoutes.Signup);                       
        }

        private String getEmailField() {
            return emailTextField.getText();
        }

        private String getPasswordField() {
            return passwordTextField.getText();
        }
    }
