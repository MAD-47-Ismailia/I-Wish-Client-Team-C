/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.teamc.iwish.client.domain.repository;

import com.teamc.iwish.client.domain.Exceptions.AuthException;

/**
 *
 * @author youssefmohamed
 */
public interface AuthRepository {
    
    public void login(String email, String password) throws AuthException;
    
    public void signup(String name, String username, String email, String password);
    
    public void logout();
    boolean isEmailTaken(String email);

    boolean isUsernameTaken(String username);
    
}
