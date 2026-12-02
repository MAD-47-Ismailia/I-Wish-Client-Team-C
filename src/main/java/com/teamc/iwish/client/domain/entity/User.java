/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

/**
 *
 * @author youssefmohamed
 */
public class User {
    int id;
    String fullName;
    String username;
    String email;
    
    public User(
            int id,
            String fullName,
            String username,
            String email
    ) {
        this.id = id;
        this.fullName = fullName;
        this.username = username;
        this.email = email;
    }
    
    public int getId() {
        return this.id;
    }
    
    public String getFullName() {
        return this.fullName;
    }
    
    public String getUsername() {
        return this.username;
    }
    
    public String getEmail() {
        return this.email;
    }
}
