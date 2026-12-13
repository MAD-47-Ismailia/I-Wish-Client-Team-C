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
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author DAR_MR
 */
public class WishListRepositoryImpl implements WishListRepository {

//     @Override
//    public List<Product> getProducts() {
//        //  replace mock data with GET /products from the server
//        List<Product> products = new ArrayList<>();
//        products.add(new Product(1, "Wireless Headphones", "Bluetooth over-ear headphones", 1500.0));
//        products.add(new Product(2, "Smart Watch", "Fitness tracking and heart rate", 3200.0));
//        products.add(new Product(3, "Coffee Maker", "Drip coffee maker, 1.2 L", 950.5));
//        products.add(new Product(4, "Backpack", "Laptop backpack, 15 inch", 600.0));
//        products.add(new Product(5, "E-book Reader", "6 inch screen, 8 GB storage", 4100.0));
//        return products;
//    }
//
//    @Override
//    public void addProductToUserProductTable(int userId, int productId) {
//    }
//    
    
    
    
    private final ApiClient apiClient = new ApiClient();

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
