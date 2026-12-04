/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;

import com.teamc.iwish.client.domain.repository.AuthRepository;


/**
 *
 * @author youssefmohamed
 */
public class AuthRepositoryImpl implements AuthRepository {

    @Override
    public void login(String email, String password) {
        
    }

    @Override
    public void signup(String name, String username, String email, String password) {
        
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

    @Override
    public void addProductToUserProductTable(int userId, int productId) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

}
