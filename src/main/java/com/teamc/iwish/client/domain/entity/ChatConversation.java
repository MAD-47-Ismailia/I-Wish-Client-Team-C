/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

/**
 *
 * @author youssefmohamed
 */
public class ChatConversation {

    private Integer id;
    private String type;
    private String name;
    private Integer createdBy;
    private String createdAt;
    private Integer wishOwnerId;
    private Integer productId;

    public Integer getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public Integer getCreatedBy() {
        return createdBy;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public Integer getWishOwnerId() {
        return wishOwnerId;
    }

    public Integer getProductId() {
        return productId;
    }

    public boolean isPrivate() {
        return "PRIVATE".equals(type);
    }

    public boolean isSecret() {
        return "SECRET".equals(type);
    }
}
