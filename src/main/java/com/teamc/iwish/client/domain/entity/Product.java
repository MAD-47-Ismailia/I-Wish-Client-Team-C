/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

/**
 *
 * @author youssefmohamed
 */
public class Product {
    int id;
    String name;
    String description;
    Double price;
    String imageUrl;     
    
    public Product(
            int id,
            String name,
            String description,
            Double price
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
    }
    
    public int getId() {
        return this.id;
    }
    
    public String getName() {
        return this.name;
    }
    
    public String getDescription() {
        return this.description;
    }
    
    public Double getPrice() {
        return this.price;
    }
    public String getImageUrl() { return imageUrl; }

}
