/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

/**
 *
 * @author youssefmohamed
 */
public class ChatMessage {

    private Integer id;
    private Integer conversationId;
    private Integer senderId;
    private String content;
    private String createdAt;

    public Integer getId() {
        return id;
    }

    public Integer getConversationId() {
        return conversationId;
    }

    public Integer getSenderId() {
        return senderId;
    }

    public String getContent() {
        return content;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}