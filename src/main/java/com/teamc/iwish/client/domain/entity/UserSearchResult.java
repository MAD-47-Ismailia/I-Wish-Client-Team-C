/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

/**
 *
 * @author MGamal
 */
public class UserSearchResult {
    private int id;
    private String username;
    private String fullName;
    private String friendshipStatus;    // null, pending, accepted, declined
    private Integer friendshipSenderId; // null when there is no relationship

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getFullName() { return fullName; }
    public String getFriendshipStatus() { return friendshipStatus; }
    public Integer getFriendshipSenderId() { return friendshipSenderId; }   
}
