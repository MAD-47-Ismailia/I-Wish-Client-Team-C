/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;

import com.google.gson.Gson;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.domain.entity.Friend;
import com.teamc.iwish.client.domain.entity.FriendRequest;
import com.teamc.iwish.client.domain.entity.UserSearchResult;
import com.teamc.iwish.client.domain.repository.FriendRepository;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 *
 * @author compumart stores
 */
public class FriendRepositoryImpl  implements FriendRepository{
    
    private final ApiClient apiClient = new ApiClient(new ConnectionManager());
    private final Gson gson = new Gson();

     @Override
    public List<UserSearchResult> searchUsers(int userId, String query) {
        String q = URLEncoder.encode(query, StandardCharsets.UTF_8).replace("+", "%20");
        ApiResponse response = apiClient.get("/friends/search?userId=" + userId + "&q=" + q);
        check(response);
        return JsonUtil.toList(response.getBody(), UserSearchResult.class);
    }

    @Override
    public List<FriendRequest> getIncomingRequests(int userId) {
        ApiResponse response = apiClient.get("/friends/requests?userId=" + userId);
        check(response);
        return JsonUtil.toList(response.getBody(), FriendRequest.class);
    }

    @Override
    public List<Friend> getFriends(int userId) {
        ApiResponse response = apiClient.get("/friends?userId=" + userId);
        check(response);
        return JsonUtil.toList(response.getBody(), Friend.class);
    }

    @Override
    public void sendRequest(int userId, String friendUsername) {
        String json = gson.toJson(Map.of("userId", userId, "friendUsername", friendUsername));
        check(apiClient.post("/friends/requests", json));
    }

    @Override
    public void answerRequest(int friendshipId, int userId, String decision) {
        String json = gson.toJson(Map.of("friendshipId", friendshipId, "userId", userId, "decision", decision));
        check(apiClient.put("/friends/requests", json));
    }

    // same style as WishListRepositoryImpl: any failure becomes a RuntimeException
    private void check(ApiResponse response) {
        if (!response.isSuccess()) {
            throw new RuntimeException(response.getError() + " " + response.getBody());
        }
    }
    
        @Override
    public void removeFriend(int userId, int friendId) {
        check(apiClient.delete("/friends?userId=" + userId + "&friendId=" + friendId));
    }
    @Override
    public void cancelRequest(int userId, int friendId) {
        check(apiClient.delete("/friends/requests?userId=" + userId + "&friendId=" + friendId));
    }
    
}
