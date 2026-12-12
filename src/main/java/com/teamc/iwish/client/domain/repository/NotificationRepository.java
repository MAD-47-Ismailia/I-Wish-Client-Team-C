/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.teamc.iwish.client.domain.repository;

import com.teamc.iwish.client.domain.entity.Notification;
import java.io.IOException;
import java.util.List;

/**
 *
 * @author DAR_MR
 */
public interface NotificationRepository {
    List<Notification> getNotifications(int userId) throws IOException;
}
