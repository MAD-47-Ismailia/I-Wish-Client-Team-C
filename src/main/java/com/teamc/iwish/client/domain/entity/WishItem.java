package com.teamc.iwish.client.domain.entity;

public class WishItem {
    private int id;
    private String name;
    private double price;
    private double raised;
    private String imageUrl;


    public String getName() { return name; }
    public double getPrice() { return price; }
    public double getRaised() { return raised; }
    public String getImageUrl() { return imageUrl; }
    public int getId() { return id; }
}