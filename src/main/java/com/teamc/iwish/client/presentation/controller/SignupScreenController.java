/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller;

import com.teamc.iwish.client.data.remote.AuthRepositoryImpl;
import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.domain.usecase.SignupUseCase;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;

/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class SignupScreenController implements Initializable {

    private SignupUseCase signupUseCase;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    private Navigator navigator;
    private AuthRepository authRepo;

  public SignupScreenController(AuthRepository authRepository, Navigator navigator) {
    this.navigator=navigator;
    this.authRepo=authRepository;
    
}
    @Override
    public void initialize(URL url, ResourceBundle rb) {
         //dependecy inversion which means usecase do not depend in any impl it just depend om the contract(authRepo)
      //   AuthRepository  authRepo=new AuthRepositoryImpl();    
         signupUseCase =new SignupUseCase(authRepo);
       
    }  
    @FXML
    private void onNavigateToLoginButtonClicked(ActionEvent event) {
        navigator.navigateTo(NavigationRoutes.login);
      
    }

    @FXML
    private void onCreateAccountClicked(ActionEvent event) {
        String fullName = fullNameField.getText();
        String userName = usernameField.getText();
       String email = emailField.getText();
       String password = passwordField.getText();
       boolean isValid= signupUseCase.execute(fullName, userName, email, password);
       
       if(isValid) {
       Alert myAlert1=new Alert(Alert.AlertType.INFORMATION);
       myAlert1.setTitle("Signup Successful");
       myAlert1.setContentText("Your data passed validation successfully.");
       myAlert1.showAndWait();
       
       }
       else{
        Alert myAlert2=new Alert(Alert.AlertType.INFORMATION);
       myAlert2.setTitle("Signup Failed");
       myAlert2.setContentText("Invalid data,Please check your entered data");
       myAlert2.showAndWait();
       }
    }
    
}
 