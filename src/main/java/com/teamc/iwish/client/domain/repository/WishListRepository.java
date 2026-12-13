/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.teamc.iwish.client.domain.repository;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;

import com.teamc.iwish.client.domain.entity.Product;
import java.util.List;

/**
 *
 * @author DAR_MR
 */
public interface WishListRepository {
    public List<Product> getProducts();
    public void addProductToUserProductTable(int userId, int productId);
}
