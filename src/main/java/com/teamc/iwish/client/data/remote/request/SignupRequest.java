/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote.request;

/**
 *
 * @author DAR_MR
 */
public class SignupRequest {
    private String fullname;
    private String username;
    private String email;
    private String password;
     
    public SignupRequest(){     
}  
    public SignupRequest(String fullname,String username,String email,String password ){    
        this.fullname=fullname;
        this.username=username;
        this.email=email;
        this.password=password;
}
    
    public void setFullName(String fullname) {
        this.fullname = fullname;
    }
    
    public void setUserName(String username) {
        this.username = username;
    }
     public void setEmail(String email) {
        this.email = email;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    
    public String getFullName() {
        return this.fullname;
    }
    
    public String getUserName() {
        return this.username;
    }
    public String getEmail() {
        return this.email;
    }
    public String getPassword() {
        return this.password;
    }
    
}
