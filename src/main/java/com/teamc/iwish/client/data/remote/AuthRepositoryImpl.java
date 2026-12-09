/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.teamc.iwish.client.data.remote.request.LoginRequest;
import com.teamc.iwish.client.data.remote.request.SignupRequest;
import com.teamc.iwish.client.domain.repository.AuthRepository;


/**
 *
 * @author youssefmohamed
 */
public class AuthRepositoryImpl implements AuthRepository {
    private ApiClient apiClient;
    private final Gson gson;
    
    public AuthRepositoryImpl(ApiClient apiClient) {
        this.apiClient = apiClient;
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    @Override
    public void login(String email, String password) {
           ApiResponse response = apiClient.post("auth/login", gson.toJson(new LoginRequest(email, password)));
           System.out.println(response.getBody());
    }

    @Override
    public void signup(String fullname, String username, String email, String password) {
          ApiResponse response= apiClient.post("auth/signup", gson.toJson(new SignupRequest(fullname,username,email,password)));
    }

    @Override
    public void logout() {

    }

    @Override
    public boolean isEmailTaken(String email) {
        return true;
    }

    @Override
    public boolean isUsernameTaken(String username) {
        return true;
    }

    
    
}