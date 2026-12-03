/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client;

import com.teamc.iwish.client.data.remote.AuthRepositoryImpl;
import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.domain.usecase.SignupUseCase;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class PrimaryController implements Initializable {

    private SignupUseCase signupUseCase;
    @FXML
    private TextField fullNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
          AuthRepository authRepo =new AuthRepositoryImpl();
          signupUseCase =new SignupUseCase(authRepo);
       
    }  
    

    @FXML
    private void onCreateAccountClicked(ActionEvent event) {
        SignupUseCase signupUseCase=new SignupUseCase(authRepo);
    }
    
}
 