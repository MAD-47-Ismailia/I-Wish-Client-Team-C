/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.auth;

import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.domain.usecase.SignupUseCase;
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
 * @author DAR_MR
 */
public class SignupScreenController implements Initializable {

    @FXML
    private TextField fullNameField;
    @FXML
    private TextField usernameField;
    @FXML
    private TextField emailField;

    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordVisibleField;
    @FXML
    private Button passwordToggleButton;

    @FXML
    private Label fullNameErrorLabel;
    @FXML
    private Label usernameErrorLabel;
    @FXML
    private Label emailErrorLabel;
    @FXML
    private Label passwordErrorLabel;

    private final Navigator navigator;
    private final SignupUseCase signupUseCase;

    public SignupScreenController(
            AuthRepository authRepository,
            Navigator navigator) {

        this.navigator = navigator;
        this.signupUseCase = new SignupUseCase(authRepository);
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {

        // Synchronize password fields.
        passwordVisibleField.textProperty().bindBidirectional(
                passwordField.textProperty()
        );

        // Clear errors while editing.
        fullNameField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        clearError(fullNameField, fullNameErrorLabel)
        );

        usernameField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        clearError(usernameField, usernameErrorLabel)
        );

        emailField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        clearError(emailField, emailErrorLabel)
        );

        passwordField.textProperty().addListener(
                (obs, oldValue, newValue) ->
                        clearError(passwordField, passwordErrorLabel)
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
    private void onCreateAccountClicked(ActionEvent event) {

        clearAllErrors();

        String fullName = fullNameField.getText().trim();
        String userName = usernameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        String error = signupUseCase.validate(
                fullName,
                userName,
                email,
                password
        );

        if (error != null) {

            showValidationError(error);

            return;
        }

        try {

            signupUseCase.signup(
                    fullName,
                    userName,
                    email,
                    password
            );

            navigator.navigateTo(NavigationRoutes.login);

        } catch (RuntimeException ex) {

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Signup Failed");
            alert.setHeaderText("Unable to create your account");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }
    }

    private void showValidationError(String error) {

        if (error.startsWith("Full name")) {
            showError(fullNameField, fullNameErrorLabel, error);

        } else if (error.startsWith("Username")) {
            showError(usernameField, usernameErrorLabel, error);

        } else if (error.startsWith("Email")) {
            showError(emailField, emailErrorLabel, error);

        } else if (error.startsWith("Password")) {
            showError(passwordField, passwordErrorLabel, error);
        }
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

    private void clearAllErrors() {

        clearError(fullNameField, fullNameErrorLabel);
        clearError(usernameField, usernameErrorLabel);
        clearError(emailField, emailErrorLabel);
        clearError(passwordField, passwordErrorLabel);
    }

    @FXML
    private void onNavigateToLoginButtonClicked(ActionEvent event) {

        navigator.navigateTo(NavigationRoutes.login);
    }
}