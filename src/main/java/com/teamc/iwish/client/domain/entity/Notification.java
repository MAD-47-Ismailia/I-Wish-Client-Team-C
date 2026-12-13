/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.domain.entity;

import com.google.gson.annotations.SerializedName;

/**
 *
 * @author DAR_MR
 */

public class Notification {

    private int id;

    @SerializedName("user_id")
    private int userId;

    @SerializedName("contribution_id")
    private int contributionId;

    private String message;
    private String type;

    public Notification(int id, int userId, int contributionId, String message) {
        this.id = id;
        this.userId = userId;
        this.contributionId = contributionId;
        this.message = message;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public int getContributionId() { return contributionId; }
    public String getMessage() { return message; }
    public String getType() { return type; }
}