/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote.request;

import java.math.BigDecimal;

/**
 *
 * @author youssefmohamed
 */
public class ContributionRequest {

    private final int userId;
    private final int wishOwnerId;
    private final int productId;
    private final BigDecimal amount;

    public ContributionRequest(
            int userId,
            int wishOwnerId,
            int productId,
            BigDecimal amount
    ) {
        this.userId = userId;
        this.wishOwnerId = wishOwnerId;
        this.productId = productId;
        this.amount = amount;
    }

    public int getUserId() {
        return userId;
    }

    public int getWishOwnerId() {
        return wishOwnerId;
    }

    public int getProductId() {
        return productId;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}