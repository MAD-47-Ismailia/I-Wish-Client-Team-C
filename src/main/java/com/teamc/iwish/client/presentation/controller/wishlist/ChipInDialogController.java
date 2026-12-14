/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.wishlist;

import com.teamc.iwish.client.domain.entity.ContributionResult;
import com.teamc.iwish.client.domain.repository.ContributionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.Consumer;

import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;


/**
 * FXML Controller class
 *
 * @author youssefmohamed
 */
public class ChipInDialogController  implements Initializable {

    @FXML
    private ImageView productImageView;
    @FXML
    private Label productNameLabel;
    @FXML
    private Label remainingLabel;
    @FXML
    private TextField amountField;
    @FXML
    private Label errorLabel;
    @FXML
    private Button finishButton;
    @FXML
    private Button sendButton;
    @FXML
    private Button amount10Button;
    @FXML
    private Button amount25Button;
    @FXML
    private Button amount50Button;

    private ContributionRepository contributionRepository;

    private int userId;
    private int wishOwnerId;
    private int productId;
    private String friendName;
    private String productName;
    private String imageUrl;
    private BigDecimal productPrice = BigDecimal.ZERO;
    private BigDecimal totalRaised = BigDecimal.ZERO;
    private BigDecimal remainingAmount = BigDecimal.ZERO;
    private Runnable onClose;
    private Consumer<ContributionResult> onSuccess;
    private boolean submitting = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        errorLabel.setText("");
    }

    public void setContributionRepository(
            ContributionRepository contributionRepository
    ) {
        this.contributionRepository = contributionRepository;
    }

    public void setContributionData(
            int userId,
            int wishOwnerId,
            int productId,
            String friendName,
            String productName,
            BigDecimal productPrice,
            BigDecimal totalRaised,
            String imageUrl
    ) {
        this.userId = userId;
        this.wishOwnerId = wishOwnerId;
        this.productId = productId;

        this.friendName = friendName;
        this.productName = productName;
        this.productPrice = productPrice == null
                ? BigDecimal.ZERO : productPrice;
        this.totalRaised = totalRaised == null
                ? BigDecimal.ZERO : totalRaised;
        this.imageUrl = imageUrl;

        this.remainingAmount = this.productPrice.subtract(this.totalRaised);

        if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
            remainingAmount = BigDecimal.ZERO;
        }

        updateDialog();
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }

    public void setOnSuccess(Consumer<ContributionResult> onSuccess) {
        this.onSuccess = onSuccess;
    }

    private void updateDialog() {
        productNameLabel.setText(
                productName == null ? "" : productName
        );

        remainingLabel.setText(
                "For " + (friendName == null ? "your friend" : friendName)
                + " • $" + formatMoney(remainingAmount)
                + " remaining of $" + formatMoney(productPrice)
        );

        finishButton.setText(
                "Finish ($" + formatMoney(remainingAmount) + ")"
        );

        amount10Button.setDisable(
                remainingAmount.compareTo(new BigDecimal("10")) < 0
        );

        amount25Button.setDisable(
                remainingAmount.compareTo(new BigDecimal("25")) < 0
        );

        amount50Button.setDisable(
                remainingAmount.compareTo(new BigDecimal("50")) < 0
        );

        loadProductImage();
    }

    private void loadProductImage() {
        if (imageUrl == null || imageUrl.isBlank()) {
            productImageView.setImage(null);
            return;
        }

        try {
            productImageView.setImage(new Image(imageUrl, true));
        } catch (IllegalArgumentException exception) {
            productImageView.setImage(null);
        }
    }

    @FXML
    private void select10() {
        selectAmount(new BigDecimal("10"));
    }

    @FXML
    private void select25() {
        selectAmount(new BigDecimal("25"));
    }

    @FXML
    private void select50() {
        selectAmount(new BigDecimal("50"));
    }

    @FXML
    private void selectRemaining() {
        selectAmount(remainingAmount);
    }

    private void selectAmount(BigDecimal amount) {
        amountField.setText(formatMoney(amount));
        errorLabel.setText("");
    }

    @FXML
    private void onSendContribution() {

        if (submitting) {
            return;
        }

        if (contributionRepository == null) {
            showError("Contribution service is not available.");
            return;
        }

        BigDecimal amount = validateAmount();

        if (amount == null) {
            return;
        }

        submitContribution(amount);
    }

    private BigDecimal validateAmount() {

        String input = amountField.getText();

        if (input == null || input.isBlank()) {
            showError("Please enter a contribution amount.");
            return null;
        }

        BigDecimal amount;

        try {
            amount = new BigDecimal(input.trim());
        } catch (NumberFormatException exception) {
            showError("Please enter a valid amount.");
            return null;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            showError("The contribution must be greater than zero.");
            return null;
        }

        if (amount.scale() > 2) {
            showError("Please enter no more than two decimal places.");
            return null;
        }

        if (amount.compareTo(remainingAmount) > 0) {
            showError(
                    "The maximum contribution is $"
                    + formatMoney(remainingAmount) + "."
            );
            return null;
        }

        return amount;
    }

    private void submitContribution(BigDecimal amount) {

        submitting = true;
        setSubmittingState(true);
        errorLabel.setText("");

        Task<ContributionResult> task = new Task<>() {
            @Override
            protected ContributionResult call() {
                return contributionRepository.contribute(
                        userId,
                        wishOwnerId,
                        productId,
                        amount
                );
            }
        };

        task.setOnSucceeded(event -> {
            submitting = false;
            setSubmittingState(false);

            ContributionResult result = task.getValue();

            if (result == null) {
                showError("The server returned an empty response.");
                return;
            }

            if (onSuccess != null) {
                onSuccess.accept(result);
            }

            if (onClose != null) {
                onClose.run();
            }
        });

        task.setOnFailed(event -> {
            submitting = false;
            setSubmittingState(false);

            Throwable exception = task.getException();

            String message = exception == null
                    ? "Something went wrong. Please try again."
                    : exception.getMessage();

            if (message == null || message.isBlank()) {
                message = "Something went wrong. Please try again.";
            }

            showError(message);
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void setSubmittingState(boolean submitting) {
        sendButton.setDisable(submitting);
        amountField.setDisable(submitting);
        finishButton.setDisable(submitting);

        amount10Button.setDisable(submitting
                || remainingAmount.compareTo(new BigDecimal("10")) < 0);

        amount25Button.setDisable(submitting
                || remainingAmount.compareTo(new BigDecimal("25")) < 0);

        amount50Button.setDisable(submitting
                || remainingAmount.compareTo(new BigDecimal("50")) < 0);

        sendButton.setText(
                submitting ? "Sending..." : "Send Contribution ❤️"
        );
    }

    private void showError(String message) {
        errorLabel.setText(message);
    }

    private String formatMoney(BigDecimal amount) {
        return amount.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    @FXML
    private void onClose() {
        if (submitting) {
            return;
        }

        if (onClose != null) {
            onClose.run();
        }
    }
}