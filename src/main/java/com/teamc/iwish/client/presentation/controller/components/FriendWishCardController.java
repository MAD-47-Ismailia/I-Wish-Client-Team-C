/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.components;

import com.google.gson.JsonObject;
import com.teamc.iwish.client.domain.entity.ChatConversation;
import com.teamc.iwish.client.domain.entity.ContributionResult;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.repository.ChatRepository;
import com.teamc.iwish.client.domain.repository.ContributionRepository;
import com.teamc.iwish.client.presentation.controller.chat.ChatController;
import com.teamc.iwish.client.presentation.controller.wishlist.ChipInDialogController;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.util.ResourceBundle;

import javafx.concurrent.Task;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

public class FriendWishCardController implements Initializable {

    @FXML
    private Label initialsLabel;
    @FXML
    private ImageView friendImageView;
    @FXML
    private Label friendNameLabel;
    @FXML
    private Label addedLabel;
    @FXML
    private Label categoryLabel;
    @FXML
    private Label itemPlaceholder;
    @FXML
    private ImageView itemImageView;
    @FXML
    private Label priceLabel;
    @FXML
    private Label itemNameLabel;
    @FXML
    private Label descriptionLabel;
    @FXML
    private ProgressBar progressBar;
    @FXML
    private Label raisedLabel;
    @FXML
    private Label leftLabel;
    @FXML
    private StackPane itemBox;

    private JsonObject wish;

    private ChatRepository chatRepository;
    private ContributionRepository contributionRepository;
    private Navigator navigator;

    private BigDecimal productPrice = BigDecimal.ZERO;
    private BigDecimal totalRaised = BigDecimal.ZERO;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        progressBar.setProgress(0);
    }
    
    public void setWish(
            JsonObject wish,
            ChatRepository chatRepository,
            Navigator navigator,
            ContributionRepository contributionRepository
    ) {
        this.wish = wish;
        this.chatRepository = chatRepository;
        this.navigator = navigator;
        this.contributionRepository = contributionRepository;

        String owner = text("owner_name");

        productPrice = decimal("price");
        totalRaised = decimal("raised");

        double progress = 0;

        if (productPrice.compareTo(BigDecimal.ZERO) > 0) {
            progress = totalRaised
                    .divide(productPrice, 4, RoundingMode.HALF_UP)
                    .doubleValue();

            progress = Math.max(0, Math.min(1, progress));
        }

        friendNameLabel.setText(owner);
        initialsLabel.setText(
                owner.isBlank()
                        ? "?"
                        : owner.substring(0, 1).toUpperCase()
        );

        addedLabel.setText(
                "Added " + timeAgo(integer("minutes_ago"))
        );

        categoryLabel.setVisible(false);
        categoryLabel.setManaged(false);

        itemNameLabel.setText(text("name"));
        descriptionLabel.setText(text("description"));

        priceLabel.setText("$" + formatMoney(productPrice));

        raisedLabel.setText(
                "$" + formatMoney(totalRaised)
                + " raised (" + String.format("%.0f", progress * 100) + "%)"
        );

        leftLabel.setText(
                "$" + formatMoney(
                        productPrice.subtract(totalRaised).max(BigDecimal.ZERO)
                ) + " left"
        );

        progressBar.setProgress(progress);

        itemPlaceholder.setText("🎁");

        ProductImage.load((StackPane) itemPlaceholder.getParent(), text("image_url"), 438, 180);

//        String url = text("image_url");
//        if (!url.isBlank()) {
//            itemBox.setStyle("-fx-background-image: url('" + url + "');"
//                    + "-fx-background-size: cover;"
//                    + "-fx-background-position: center;");
//            itemPlaceholder.setVisible(false);
//        }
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
        return wish != null
                && wish.has(key)
                && !wish.get(key).isJsonNull()
                ? wish.get(key).getAsString()
                : "";
    }

    private int integer(String key) {
        return wish != null
                && wish.has(key)
                && !wish.get(key).isJsonNull()
                ? wish.get(key).getAsInt()
                : 0;
    }

    private BigDecimal decimal(String key) {
        return wish != null
                && wish.has(key)
                && !wish.get(key).isJsonNull()
                ? wish.get(key).getAsBigDecimal()
                : BigDecimal.ZERO;
    }

    private String formatMoney(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    @FXML
    private void onSecretChat(ActionEvent event) {

        Button button = (Button) event.getSource();
        button.setDisable(true);

        int ownerId = integer("owner_id");
        int productId = integer("product_id");
        int userId = CurrentUser.getId();

        Task<ChatConversation> task = new Task<>() {
            @Override
            protected ChatConversation call() throws Exception {
                return chatRepository.joinSecretChat(
                        ownerId,
                        productId,
                        userId
                );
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

        if (contributionRepository == null) {
            System.err.println("ContributionRepository was not injected.");
            return;
        }

        int ownerId = integer("owner_id");
        int productId = integer("product_id");

        if (ownerId <= 0 || productId <= 0) {
            System.err.println("Invalid wishlist owner ID or product ID.");
            return;
        }

        if (productPrice.compareTo(totalRaised) <= 0) {
            System.out.println("This wishlist item is already funded.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/teamc/iwish/client/wishlist/ChipInDialog.fxml"
                    )
            );

            Parent root = loader.load();

            ChipInDialogController controller = loader.getController();

            controller.setContributionRepository(contributionRepository);

            controller.setContributionData(
                    CurrentUser.getId(),
                    ownerId,
                    productId,
                    text("owner_name"),
                    text("name"),
                    productPrice,
                    totalRaised,
                    text("image_url")
            );

            // Get the current application window.
            Window ownerWindow = itemImageView.getScene().getWindow();
            Scene ownerScene = itemImageView.getScene();

            // Create the transparent overlay stage.
            Stage dialogStage = new Stage();

            dialogStage.initOwner(ownerWindow);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            // Make the overlay scene cover the entire owner window.
            double windowWidth = ownerWindow.getWidth();
            double windowHeight = ownerWindow.getHeight();

            Scene scene = new Scene(root, windowWidth, windowHeight);

            URL cssUrl = getClass().getResource(
                    "/com/teamc/iwish/client/styles.css"
            );

            if (cssUrl == null) {
                throw new IllegalStateException(
                        "Could not find styles.css at "
                        + "/com/teamc/iwish/client/styles.css"
                );
            }

            scene.getStylesheets().add(cssUrl.toExternalForm());
            scene.setFill(Color.TRANSPARENT);

            dialogStage.setScene(scene);

            // Position the overlay exactly over the application window.
            dialogStage.setX(ownerWindow.getX());
            dialogStage.setY(ownerWindow.getY());

            dialogStage.setWidth(windowWidth);
            dialogStage.setHeight(windowHeight);

            dialogStage.setResizable(false);

            // Dialog callbacks.
            controller.setOnClose(dialogStage::close);
            controller.setOnSuccess(this::handleContributionSuccess);

            dialogStage.showAndWait();

        } catch (IOException | RuntimeException exception) {
            exception.printStackTrace();
            System.err.println("Could not open Chip In dialog.");
        }
    }

    // ---------------- CONTRIBUTION SUCCESS ----------------

    private void handleContributionSuccess(ContributionResult result) {

        if (result == null) {
            return;
        }

        totalRaised = result.getTotalRaised();
        productPrice = result.getProductPrice();

        double progress = 0;

        if (productPrice.compareTo(BigDecimal.ZERO) > 0) {
            progress = totalRaised
                    .divide(productPrice, 4, RoundingMode.HALF_UP)
                    .doubleValue();

            progress = Math.max(0, Math.min(1, progress));
        }

        progressBar.setProgress(progress);

        raisedLabel.setText(
                "$" + formatMoney(totalRaised)
                + " raised (" + String.format("%.0f", progress * 100) + "%)"
        );

        leftLabel.setText(
                "$" + formatMoney(
                        productPrice.subtract(totalRaised).max(BigDecimal.ZERO)
                ) + " left"
        );
    }
}