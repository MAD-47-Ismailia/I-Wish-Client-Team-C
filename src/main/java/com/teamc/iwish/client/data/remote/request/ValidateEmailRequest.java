/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote.request;

/**
 *
 * @author DAR_MR
 */
public class ValidateEmailRequest {
    private String email;

    public ValidateEmailRequest() {
    }

    public ValidateEmailRequest(String email) {
        this.email = email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
