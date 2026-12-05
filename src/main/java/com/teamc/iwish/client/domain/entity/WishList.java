package com.teamc.iwish.client.domain.entity;

public class WishList {
    private final int userId;
    private final int productId;

    public WishList(int userId, int productId) {
        this.userId = userId;
        this.productId = productId;
    }
}