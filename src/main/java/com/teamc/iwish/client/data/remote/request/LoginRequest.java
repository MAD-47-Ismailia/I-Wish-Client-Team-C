/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote.request;

/**
 *
 * @author youssefmohamed
 */
public class LoginRequest {
    private String identifier;
    private String password;
    
    public LoginRequest() {
        
    }
    
    public LoginRequest(String identifier, String password) {
        this.identifier = identifier;
        this.password = password;
    }
    
    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getIdentifier() {
        return this.identifier;
    }
    
    public String getPassword() {
        return this.password;
    }
}
