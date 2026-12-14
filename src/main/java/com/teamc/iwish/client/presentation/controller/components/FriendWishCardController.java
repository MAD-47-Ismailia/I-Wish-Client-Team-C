/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.components;

import com.google.gson.JsonObject;
import com.teamc.iwish.client.domain.entity.ChatConversation;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import com.teamc.iwish.client.presentation.controller.ChatController;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class FriendWishCardController implements Initializable {

    @FXML private Label initialsLabel;
    @FXML private ImageView friendImageView;
    @FXML private Label friendNameLabel;
    @FXML private Label addedLabel;
    @FXML private Label categoryLabel;
    @FXML private Label itemPlaceholder;
    @FXML private ImageView itemImageView;
    @FXML private Label priceLabel;
    @FXML private Label itemNameLabel;
    @FXML private Label descriptionLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label raisedLabel;
    @FXML private Label leftLabel;

    private JsonObject wish;
    private ChatRepository chatRepository;
    private Navigator navigator;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
    }

    public void setWish(JsonObject wish, ChatRepository chatRepository, Navigator navigator) {
        this.wish = wish;
        this.chatRepository = chatRepository;
        this.navigator = navigator;

        String owner = text("owner_name");
        double price = wish.get("price").getAsDouble();
        double raised = wish.get("raised").getAsDouble();
        double progress = price > 0 ? Math.min(1, raised / price) : 0;

        friendNameLabel.setText(owner);
        initialsLabel.setText(owner.isBlank() ? "?" : owner.substring(0, 1).toUpperCase());
        addedLabel.setText("Added " + timeAgo(wish.get("minutes_ago").getAsInt()));
        categoryLabel.setVisible(false);
        itemNameLabel.setText(text("name"));
        descriptionLabel.setText(text("description"));
        priceLabel.setText(String.format("$%.2f", price));
        raisedLabel.setText(String.format("$%.2f raised (%.0f%%)", raised, progress * 100));
        leftLabel.setText(String.format("$%.2f left", Math.max(0, price - raised)));
        progressBar.setProgress(progress);
        itemPlaceholder.setText("🎁");
        ProductImage.load((StackPane) itemPlaceholder.getParent(), text("image_url"), 100);
    }

    private String timeAgo(int minutes) {
        if (minutes < 60) {
            return minutes + " min ago";
        }
        if (minutes < 1440) {
            return (minutes / 60) + " h ago";
        }
        return (minutes / 1440) + " d ago";
    }

    private String text(String key) {
        return wish.has(key) && !wish.get(key).isJsonNull() ? wish.get(key).getAsString() : "";
    }

    @FXML
    private void onSecretChat(ActionEvent event) {
        Button button = (Button) event.getSource();
        button.setDisable(true);
        int ownerId = wish.get("owner_id").getAsInt();
        int productId = wish.get("product_id").getAsInt();
        int userId = CurrentUser.getId();

        Task<ChatConversation> task = new Task<>() {
            @Override
            protected ChatConversation call() throws Exception {
                return chatRepository.joinSecretChat(ownerId, productId, userId);
            }
        };
        task.setOnSucceeded(e -> {
            ChatController.openOnLoad(task.getValue().getId());
            navigator.navigateTo(NavigationRoutes.ChatPage);
        });
        task.setOnFailed(e -> {
            button.setDisable(false);
            button.setText("Failed, try again");
            task.getException().printStackTrace();
        });
        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    @FXML
    private void onChipIn(ActionEvent event) {
    }
}