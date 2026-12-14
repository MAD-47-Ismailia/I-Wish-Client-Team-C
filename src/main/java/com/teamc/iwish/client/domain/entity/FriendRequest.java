/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

/**
 *
 * @author MGamal
 */
public class FriendRequest {
    
    private int id;
    private int senderId;
    private String senderUsername;
    private String createdAt;   

    public int getId() { return id; }
    public int getSenderId() { return senderId; }
    public String getSenderUsername() { return senderUsername; }
    public String getCreatedAt() { return createdAt; }
    
}
