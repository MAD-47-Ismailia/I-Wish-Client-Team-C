/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;

import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.teamc.iwish.client.data.remote.request.LoginRequest;
import com.teamc.iwish.client.data.remote.request.SignupRequest;
import com.teamc.iwish.client.data.remote.request.ValidateEmailRequest;
import com.teamc.iwish.client.data.remote.request.ValidateUsernameRequest;
import com.teamc.iwish.client.domain.Exceptions.AuthException;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.repository.AuthRepository;
import java.util.Map;


/**
 *
 * @author youssefmohamed
 */
public class AuthRepositoryImpl implements AuthRepository {
    private ApiClient apiClient;
    private final Gson gson;
    
    public AuthRepositoryImpl(ApiClient apiClient) throws AuthException {
        this.apiClient = apiClient;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    @Override
    public void login(String email, String password) throws AuthException{
        try {
            ApiResponse response = apiClient.post(
                    "auth/login",
                    gson.toJson(new LoginRequest(email, password))
            );

            ensureSuccessful(response);

            Map<String, Object> result = gson.fromJson(response.getBody(), Map.class);
            Map<String, Object> user = (Map<String, Object>) result.get("user");
            CurrentUser.setId(((Number) user.get("id")).intValue());

        } catch (AuthException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new AuthException("An error occurred while logging in.", ex);
        }
    }

    @Override
    public void signup(
            String fullname,
            String username,
            String email,
            String password) {

        try {
            ApiResponse response = apiClient.post(
                    "auth/signup",
                    gson.toJson(
                            new SignupRequest(
                                    fullname,
                                    username,
                                    email,
                                    password
                            )
                    )
            );

            ensureSuccessful(response);

        } catch (AuthException ex) {
            throw new RuntimeException(
                    "Unable to create your account: " + ex.getMessage(),
                    ex
            );
        }
    }

    @Override
    public void logout() {

    }

    @Override
    public boolean isEmailTaken(String email) {
    ApiResponse response = apiClient.post(
        "auth/email",
        gson.toJson(new ValidateEmailRequest(email))
    );

    Map<String, Object> result =
        gson.fromJson(response.getBody(), Map.class);

    if (!result.containsKey("available")) {
        throw new RuntimeException("Invalid server response: " + response.getBody());
    }

    return !((Boolean) result.get("available"));
    }

    @Override
    public boolean isUsernameTaken(String username) {
        ApiResponse response = apiClient.post(
            "auth/username",
            gson.toJson(new ValidateUsernameRequest(username))
        );

        Map<String, Object> result =
            gson.fromJson(response.getBody(), Map.class);

        if (!result.containsKey("available")) {
            throw new RuntimeException("Invalid server response: " + response.getBody());
        }

        return !((Boolean) result.get("available"));
    }
    
    private void ensureSuccessful(ApiResponse response)
            throws AuthException {

        if (response == null) {
            throw new AuthException(
                    "No response received from the server."
            );
        }

        // Check the HTTP status code here.
        if (response.getStatusCode() < 200
                || response.getStatusCode() >= 300) {

            String message = response.getBody();

            if (message == null || message.isBlank()) {
                message = "The server returned an error.";
            }

            throw new AuthException(message);
        }
    }
}