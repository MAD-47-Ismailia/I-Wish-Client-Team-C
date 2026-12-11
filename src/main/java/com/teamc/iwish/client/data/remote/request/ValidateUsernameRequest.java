/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote.request;

/**
 *
 * @author DAR_MR
 */
public class ValidateUsernameRequest {
    private String username;

    public ValidateUsernameRequest() {
    }

    public ValidateUsernameRequest(String username) {
        this.username = username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
