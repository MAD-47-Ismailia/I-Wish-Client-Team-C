/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.notification;

import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.entity.Notification;
import com.teamc.iwish.client.domain.repository.NotificationRepository;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.scene.media.MediaView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.scene.text.TextAlignment;
import javafx.util.Duration;
/**
 *
 * @author DAR_MR
 */
public class NotificationController implements Initializable {

    private final Navigator navigator;
    private final NotificationRepository notificationRepository;

    private static final String VIDEO_FOLDER = "/com/teamc/iwish/client/video/";

    // ضيف هنا أسماء الفيديوهات اللي في فولدر video
    private static final String[] VIDEOS = {
        "celebration.mp4", "celebration2.mp4", "celebration3.mp4"
    };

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
            if (isOwnerNotification(n)) {
               
                HBox row = buildRow("🎬", "Gift Received + Short Video!", n.getMessage());
                Button watch = new Button("Watch Reveal");
                watch.getStyleClass().add("watch-btn");
                watch.setMinWidth(Region.USE_PREF_SIZE);
                watch.setOnAction(e -> playCelebration(n));
                row.getChildren().add(watch);
                notificationList.getChildren().add(row);
            } else {
                
                 HBox card = buildBuyerCard(n.getMessage());
                 VBox.setMargin(card, new Insets(14, 0, 14, 0));
                 notificationList.getChildren().add(card);
            }
        }
    }

    private boolean isOwnerNotification(Notification n) {
        return "OWNER_COMPLETED".equals(n.getType());
    }

    
    private URL pickVideo(int notificationId) {
        List<URL> found = new ArrayList<>();
        for (String name : VIDEOS) {
            URL url = getClass().getResource(VIDEO_FOLDER + name);
            if (url != null) {
                found.add(url);
            }
        }
        return found.isEmpty() ? null : found.get(notificationId % found.size());
    }

    private void playCelebration(Notification n) {
        URL video = pickVideo(n.getId());
        if (video == null) {
            showError("No video found in " + VIDEO_FOLDER);
            return;
        }

        try {
            MediaPlayer player = new MediaPlayer(new Media(video.toExternalForm()));

            // الفيديو بيتظبط جوه المربع ده سواء كان طولي أو عرضي
            MediaView view = new MediaView(player);
            view.setFitWidth(480);
            view.setFitHeight(420);
            view.setPreserveRatio(true);

            StackPane videoBox = new StackPane(view);
            videoBox.setMinSize(480, 420);
            videoBox.setMaxSize(480, 420);
            videoBox.setStyle("-fx-background-color: black;");

            Label title = new Label("🎉 Your wish is complete!");
            title.setStyle("-fx-text-fill: white; -fx-font-size: 22px; -fx-font-weight: bold;");

            Label text = new Label(n.getMessage());
            text.setWrapText(true);
            text.setMaxWidth(480);
            text.setTextAlignment(TextAlignment.CENTER);
            text.setStyle("-fx-text-fill: #F7DDE6; -fx-font-size: 14px;");

            Button replay = new Button("↻ Replay");
            replay.setStyle("-fx-background-color: #FF3D6E; -fx-background-radius: 14px;"
                    + " -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 10px 28px;"
                    + " -fx-cursor: hand;");
            replay.setOnAction(e -> {
                player.seek(Duration.ZERO);
                player.play();
            });

            Button close = new Button("Close");
            close.setStyle("-fx-background-color: white; -fx-background-radius: 14px;"
                    + " -fx-text-fill: #2B1B17; -fx-font-weight: bold; -fx-padding: 10px 28px;"
                    + " -fx-cursor: hand;");

            HBox buttons = new HBox(12, replay, close);
            buttons.setAlignment(Pos.CENTER);

            VBox root = new VBox(16, title, videoBox, text, buttons);
            root.setAlignment(Pos.CENTER);
            root.setPadding(new Insets(24));
            root.setStyle("-fx-background-color: #2B1B17;");

            Stage stage = new Stage();
            stage.setTitle("Gift Reveal");
            stage.initOwner(notificationList.getScene().getWindow());
            stage.initModality(Modality.WINDOW_MODAL);
            stage.setResizable(false);
            stage.setScene(new Scene(root));
            stage.setOnHidden(e -> player.dispose());
            close.setOnAction(e -> stage.close());

            player.setOnError(() -> showError("Could not play the video: "
                    + player.getError().getMessage()));
            player.setAutoPlay(true);
            stage.show();
        } catch (MediaException ex) {
            showError("Could not play the video: " + ex.getMessage());
        }
    }

    private void showError(String text) {
        new Alert(Alert.AlertType.ERROR, text).show();
    }
// كارت المساهم: الهدية اكتملت
    private HBox buildBuyerCard(String message) {
        Label icon = new Label("🎉");
        icon.getStyleClass().add("buyer-icon");

        Label title = new Label("Gift Goal Completed!");
        title.getStyleClass().add("notif-title");

        Label text = new Label(message);
        text.getStyleClass().add("notif-message");
        text.setWrapText(true);

        VBox content = new VBox(6, title, text);
        HBox.setHgrow(content, Priority.ALWAYS);

        Label badge = new Label("✓ 100% funded");
        badge.getStyleClass().add("buyer-badge");
        badge.setMinWidth(Region.USE_PREF_SIZE);

        HBox card = new HBox(22, icon, content, badge);
        card.setAlignment(Pos.CENTER_LEFT);
        card.getStyleClass().add("buyer-card");
        return card;
    }
    private void showEmptyMessage(String text) {
        notificationList.getChildren().clear();
        Label label = new Label(text);
        label.getStyleClass().add("notif-empty");
        notificationList.getChildren().add(label);
    }

   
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

    @FXML
    private void goProfile() {
        navigator.navigateTo(NavigationRoutes.ProfilePage);
    }
}