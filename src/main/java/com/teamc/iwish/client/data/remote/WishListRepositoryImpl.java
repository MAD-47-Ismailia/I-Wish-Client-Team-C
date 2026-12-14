/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;

import com.google.gson.Gson;
import com.teamc.iwish.client.domain.entity.Product;
import com.teamc.iwish.client.domain.entity.WishList;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import java.util.List;

/**
 *
 * @author DAR_MR
 */
public class WishListRepositoryImpl implements WishListRepository {
    
    private final ApiClient apiClient;
    public WishListRepositoryImpl(ApiClient apiClient) {
        this.apiClient = apiClient;
    }

    @Override
    public List<Product> getProducts() {
        ApiResponse response = apiClient.get("/products");
        if (!response.isSuccess()) {
            throw new RuntimeException(response.getError());
        }
        return JsonUtil.toList(response.getBody(), Product.class);
    }

    @Override
    public void addProductToUserProductTable(int userId, int productId) {
        String json = new Gson().toJson(new WishList(userId, productId));
        ApiResponse response = apiClient.post("/wishlist", json);
        if (!response.isSuccess()) {
            throw new RuntimeException(response.getError() + " " + response.getBody());
        }
    }
}
