/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.repository;

import com.teamc.iwish.client.domain.entity.ChatConversation;
import com.teamc.iwish.client.domain.entity.ChatMessage;

import java.io.IOException;
import java.util.List;
/**
 *
 * @author youssefmohamed
 */
public interface ChatRepository {

    List<ChatConversation> getConversations(int userId)
            throws IOException;

    ChatConversation createPrivateChat(
            int user1Id,
            int user2Id,
            int createdBy
    ) throws IOException;

    ChatConversation joinSecretChat(
            int wishOwnerId,
            int productId,
            int userId
    ) throws IOException;

    List<ChatMessage> getMessages(
            int conversationId,
            int userId,
            int limit,
            int offset
    ) throws IOException;

    ChatMessage sendMessage(
            int conversationId,
            int userId,
            String content
    ) throws IOException;
}
