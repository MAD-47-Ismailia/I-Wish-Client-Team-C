/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.data.remote.response;

import java.math.BigDecimal;

/**
 *
 * @author youssefmohamed
 */
public class ContributionResponse {

    private String message;
    private int contributionId;
    private BigDecimal amount;
    private BigDecimal totalRaised;
    private BigDecimal productPrice;
    private BigDecimal remainingAmount;
    private BigDecimal percentage;
    private boolean completed;

    
    
    public String getMessage() {
        return message;
    }

    public int getContributionId() {
        return contributionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getTotalRaised() {
        return totalRaised;
    }

    public BigDecimal getProductPrice() {
        return productPrice;
    }

    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public boolean isCompleted() {
        return completed;
    }
}