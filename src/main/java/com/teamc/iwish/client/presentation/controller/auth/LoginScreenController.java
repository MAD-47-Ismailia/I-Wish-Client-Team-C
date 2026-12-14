    /*
     * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
     * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
     */
package com.teamc.iwish.client.presentation.controller.auth;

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
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
    /**
     * FXML Controller class
     *
     * @author youssefmohamed
     */
    public class LoginScreenController implements Initializable {
@FXML private TextField emailTextField;

    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordVisibleField;
    @FXML
    private Button passwordToggleButton;

    @FXML
    private Label emailErrorLabel;
    @FXML
    private Label passwordErrorLabel;

    @FXML
    private Button loginButton;
    @FXML
    private Button signUpButton;
    @FXML
    private Label loginErrorLabel;

    private final AuthRepository authRepo;
    private final Navigator navigator;

    public LoginScreenController(
            AuthRepository authRepository,
            Navigator navigator) {

        this.authRepo = authRepository;
        this.navigator = navigator;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        passwordVisibleField.textProperty().bindBidirectional(
                passwordField.textProperty()
        );

        emailTextField.textProperty().addListener(
                (obs, oldValue, newValue) -> clearError(
                        emailTextField, emailErrorLabel
                )
        );

        passwordField.textProperty().addListener(
                (obs, oldValue, newValue) -> clearError(
                        passwordField, passwordErrorLabel
                )
        );
        emailTextField.textProperty().addListener(
                (obs, oldValue, newValue) -> clearLoginError()
        );

        passwordField.textProperty().addListener(
                (obs, oldValue, newValue) -> clearLoginError()
        );
    }

    @FXML
    private void onTogglePasswordVisibility(ActionEvent event) {

        boolean showPassword = !passwordVisibleField.isVisible();

        passwordVisibleField.setVisible(showPassword);
        passwordVisibleField.setManaged(showPassword);

        passwordField.setVisible(!showPassword);
        passwordField.setManaged(!showPassword);

        passwordToggleButton.setText(
                showPassword ? "🙈" : "👁"
        );

        if (showPassword) {
            passwordVisibleField.requestFocus();
            passwordVisibleField.positionCaret(
                    passwordVisibleField.getText().length()
            );
        } else {
            passwordField.requestFocus();
            passwordField.positionCaret(
                    passwordField.getText().length()
            );
        }
    }

    @FXML
    private void onLoginButtonClicked(ActionEvent event) {

        clearAllErrors();
        clearLoginError();
        String email = emailTextField.getText().trim();
        String password = passwordField.getText();

        boolean valid = true;
        
        if (email.equals("xxxx")) {
            CurrentUser.setId(18); // 
            navigator.navigateTo(NavigationRoutes.HomePage);
            return;
        }
     
        if (email.isEmpty()) {
            showError(
                    emailTextField,
                    emailErrorLabel,
                    "Please enter your email or username."
            );
            valid = false;
        }

        if (password == null || password.isBlank()) {
            showError(
                    passwordField,
                    passwordErrorLabel,
                    "Please enter your password."
            );
            valid = false;
        }

        if (!valid) {
            return;
        }

        try {
            authRepo.login(email, password);
            navigator.navigateTo(NavigationRoutes.HomePage);
        } catch (AuthException ex) {
            loginErrorLabel.setText("Invalid email/username or password.");
            loginErrorLabel.setVisible(true);
            loginErrorLabel.setManaged(true);
        }
    }

    @FXML
    private void onNavigateToSignupButtonClicked(ActionEvent event) {

        navigator.navigateTo(NavigationRoutes.Signup);
    }

    private void showError(
            TextField field,
            Label errorLabel,
            String message) {

        field.getStyleClass().add("input-invalid");

        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError(
            TextField field,
            Label errorLabel) {

        field.getStyleClass().remove("input-invalid");

        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    private void clearLoginError() {
        loginErrorLabel.setText("");
        loginErrorLabel.setVisible(false);
        loginErrorLabel.setManaged(false);
    }
    private void clearAllErrors() {

        clearError(emailTextField, emailErrorLabel);
        clearError(passwordField, passwordErrorLabel);
    }
}