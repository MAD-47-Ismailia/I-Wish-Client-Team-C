/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.teamc.iwish.client.domain.repository;

import com.teamc.iwish.client.domain.entity.Friend;
import com.teamc.iwish.client.domain.entity.FriendRequest;
import com.teamc.iwish.client.domain.entity.UserSearchResult;
import java.util.List;

/**
 *
 * @author compumart stores
 */
public interface FriendRepository {
    
    List<UserSearchResult> searchUsers(int userId, String query);
    List<FriendRequest> getIncomingRequests(int userId);
    List<Friend> getFriends(int userId);
    void sendRequest(int userId, String friendUsername);
    void answerRequest(int friendshipId, int userId, String decision); // "accepted" or "declined"
    void removeFriend(int userId, int friendId);
    void cancelRequest(int userId, int friendId);
}
