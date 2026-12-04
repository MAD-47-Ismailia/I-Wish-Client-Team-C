/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

/**
 *
 * @author DAR_MR
 */
public class MockWishItem {

    private int productId;
    private String name;
    private String description;
    private Double price;
    private String category;
    private String reason;

    public MockWishItem(int productId, String name, String description,Double price, String category, String reason) {

        this.productId = productId;
        this.name = name;
        this.description = description;
        this.price = price;
        this.category = category;
        this.reason = reason;
    }

      public int getProductId() {
         return productId;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Double getPrice() {
           return price;
    }

       public String getCategory() {
         return category;
    }

      public String getReason() {
            return reason;
    }
}
