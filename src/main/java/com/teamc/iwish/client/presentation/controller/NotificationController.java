/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller;

import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.entity.Notification;
import com.teamc.iwish.client.domain.repository.NotificationRepository;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
/**
 *
 * @author DAR_MR
 */
public class NotificationController implements Initializable {

    private final Navigator navigator;
    private final NotificationRepository notificationRepository;

    @FXML
    private VBox notificationList;

    public NotificationController(Navigator navigator, NotificationRepository notificationRepository) {
        this.navigator = navigator;
        this.notificationRepository = notificationRepository;
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        loadNotifications();
    }

    // الطلب بيتنفذ في thread تانية عشان الشاشة متهنجش وقت الـ HTTP
    private void loadNotifications() {
        int userId = CurrentUser.getId();

        Task<List<Notification>> task = new Task<>() {
            @Override
            protected List<Notification> call() throws Exception {
                return notificationRepository.getNotifications(userId);
            }
        };

        task.setOnSucceeded(e -> showNotifications(task.getValue()));
        task.setOnFailed(e -> showEmptyMessage(
                "Could not load notifications: " + task.getException().getMessage()));

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void showNotifications(List<Notification> notifications) {
        notificationList.getChildren().clear();

        if (notifications.isEmpty()) {
            showEmptyMessage("No notifications yet 🔔");
            return;
        }

        for (Notification n : notifications) {
            // نوع الإشعار بتاع التاسك: الـ contributor بيعرف إن الهدية اكتملت
            notificationList.getChildren().add(
                    buildRow("🎉", "[Buyer] Gift Goal Completed!", n.getMessage()));
        }
    }

    private void showEmptyMessage(String text) {
        notificationList.getChildren().clear();
        Label label = new Label(text);
        label.getStyleClass().add("notif-empty");
        notificationList.getChildren().add(label);
    }

    // صف واحد في القائمة: أيقونة + عنوان + رسالة
    private HBox buildRow(String icon, String title, String message) {
        Label iconLabel = new Label(icon);
        iconLabel.getStyleClass().add("notif-icon");

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("notif-title");

        Label messageLabel = new Label(message);
        messageLabel.getStyleClass().add("notif-message");
        messageLabel.setWrapText(true);

        VBox text = new VBox(6, titleLabel, messageLabel);
        HBox.setHgrow(text, Priority.ALWAYS);

        HBox row = new HBox(22, iconLabel, text);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("notif-row");
        return row;
    }

    @FXML
    private void goHome() {
        navigator.navigateTo(NavigationRoutes.HomePage);
    }

    @FXML
    private void goChat() {
        navigator.navigateTo(NavigationRoutes.ChatPage);
    }
}