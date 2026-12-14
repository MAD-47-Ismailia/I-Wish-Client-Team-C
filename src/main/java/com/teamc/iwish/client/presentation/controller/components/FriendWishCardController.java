/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.components;

import com.teamc.iwish.client.domain.entity.ContributionResult;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.repository.ContributionRepository;
import com.teamc.iwish.client.presentation.controller.wishlist.ChipInDialogController;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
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

    private ContributionRepository contributionRepository;

    private int wishOwnerId;
    private int productId;

    private String friendName;
    private String productName;
    private String imageUrl;

    private BigDecimal productPrice = BigDecimal.ZERO;
    private BigDecimal totalRaised = BigDecimal.ZERO;

    public FriendWishCardController() {
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        progressBar.setProgress(0);
    }

    public void setContributionRepository(
            ContributionRepository contributionRepository
    ) {
        this.contributionRepository = contributionRepository;
    }

    public void setWishData(
            int wishOwnerId,
            int productId,
            String friendName,
            String productName,
            BigDecimal productPrice,
            BigDecimal totalRaised,
            String imageUrl
    ) {
        this.wishOwnerId = wishOwnerId;
        this.productId = productId;
        this.friendName = friendName;
        this.productName = productName;
        this.productPrice = productPrice == null
                ? BigDecimal.ZERO : productPrice;
        this.totalRaised = totalRaised == null
                ? BigDecimal.ZERO : totalRaised;
        this.imageUrl = imageUrl;

        updateCard();
    }

    private void updateCard() {
        friendNameLabel.setText(
                friendName == null ? "" : friendName
        );

        itemNameLabel.setText(
                productName == null ? "" : productName
        );

        priceLabel.setText("$" + formatMoney(productPrice));

        updateContributionProgress();

        loadProductImage();
    }

    private void updateContributionProgress() {
        BigDecimal remaining = productPrice.subtract(totalRaised);

        if (remaining.compareTo(BigDecimal.ZERO) < 0) {
            remaining = BigDecimal.ZERO;
        }

        double progress = 0;

        if (productPrice.compareTo(BigDecimal.ZERO) > 0) {
            progress = totalRaised
                    .divide(productPrice, 4, RoundingMode.HALF_UP)
                    .doubleValue();

            progress = Math.max(0, Math.min(1, progress));
        }

        progressBar.setProgress(progress);

        raisedLabel.setText(
                "$" + formatMoney(totalRaised) + " raised"
        );

        leftLabel.setText(
                "$" + formatMoney(remaining) + " left"
        );
    }

    private void loadProductImage() {
        if (imageUrl == null || imageUrl.isBlank()) {
            itemImageView.setImage(null);
            itemImageView.setVisible(false);
            itemPlaceholder.setVisible(true);
            itemPlaceholder.setManaged(true);
            return;
        }

        try {
            Image image = new Image(imageUrl, true);

            itemImageView.setImage(image);
            itemImageView.setVisible(true);
            itemPlaceholder.setVisible(false);
            itemPlaceholder.setManaged(false);

        } catch (IllegalArgumentException exception) {
            itemImageView.setImage(null);
            itemImageView.setVisible(false);
            itemPlaceholder.setVisible(true);
            itemPlaceholder.setManaged(true);
        }
    }

    @FXML
    private void onSecretChat(ActionEvent event) {
        // Secret chat functionality will be handled separately.
    }

    @FXML
    private void onChipIn(ActionEvent event) {

        if (contributionRepository == null) {
            System.err.println(
                    "Cannot open Chip In: ContributionRepository was not injected."
            );
            return;
        }

        if (wishOwnerId <= 0 || productId <= 0) {
            System.err.println(
                    "Cannot open Chip In: wishlist item data is invalid."
            );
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

            javafx.scene.Parent root = loader.load();

            ChipInDialogController controller = loader.getController();

            controller.setContributionRepository(contributionRepository);

            controller.setContributionData(
                    CurrentUser.getId(),
                    wishOwnerId,
                    productId,
                    friendName,
                    productName,
                    productPrice,
                    totalRaised,
                    imageUrl
            );

            Stage dialogStage = new Stage();

            dialogStage.initOwner(
                    itemImageView.getScene().getWindow()
            );

            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initStyle(StageStyle.TRANSPARENT);

            Scene scene = new Scene(root);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);

            dialogStage.setScene(scene);
            dialogStage.setResizable(false);

            controller.setOnClose(dialogStage::close);
            controller.setOnSuccess(this::handleContributionSuccess);

            dialogStage.showAndWait();

        } catch (IOException exception) {
            exception.printStackTrace();
            System.err.println("Could not open Chip In dialog.");
        }
    }

    private void handleContributionSuccess(ContributionResult result) {
        if (result == null) {
            return;
        }

        // Use the authoritative values returned by the server.
        totalRaised = result.getTotalRaised();
        productPrice = result.getProductPrice();

        updateContributionProgress();
    }

    private String formatMoney(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}