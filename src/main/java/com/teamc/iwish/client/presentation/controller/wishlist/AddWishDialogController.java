/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.wishlist;

import com.teamc.iwish.client.domain.entity.Product;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

/**
 *
 * @author DAR_MR
 */
public class AddWishDialogController implements Initializable {

    @FXML private Button closeButton;
    @FXML private VBox dropZone;
    @FXML private FlowPane galleryPane;
    @FXML private TextField nameField;
    @FXML private TextField priceField;
    @FXML private TextField descriptionField;
    @FXML private Button addWishButton;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;
    private Runnable onClose;

    private List<Product> products;
    private Product selectedProduct;
    private WishListRepository wishListRepository;
    private int userId;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        nameField.setEditable(false);
        priceField.setEditable(false);
        descriptionField.setEditable(false);
    }

    public void setWishListRepository(WishListRepository wishListRepository) {
        this.wishListRepository = wishListRepository;
        loadProducts();
    }

    private void loadProducts() {
        products = wishListRepository.getProducts();
        galleryPane.getChildren().clear();

        for (Product product : products) {
            VBox card = new VBox(5);

            Label image = new Label("🎁");
            image.getStyleClass().add("card-placeholder");

            Label name = new Label(product.getName());
            Label price = new Label(product.getPrice() + " EGP");

            card.getChildren().addAll(image, name, price);
            card.setOnMouseClicked(event -> selectProduct(product));
            galleryPane.getChildren().add(card);
        }
    }

    private void selectProduct(Product product) {
        selectedProduct = product;
        nameField.setText(product.getName());
        priceField.setText(String.valueOf(product.getPrice()));
        descriptionField.setText(product.getDescription());
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    @FXML
    private void onBrowse(MouseEvent event) {
        //later
    }

    @FXML
    private void onAddWish(ActionEvent event) {
        // TODO
    }

    @FXML
    private void onSave(ActionEvent event) {
        if (selectedProduct == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setContentText("Please select a product first.");
            alert.showAndWait();
            return;
        }
        int productId = selectedProduct.getId();
        wishListRepository.addProductToUserProductTable(userId, productId);

        onCancel(event);
    }

    @FXML
    private void onCancel(ActionEvent event) {
        if (onClose != null) {
            onClose.run();
        }
    }

    public void setOnClose(Runnable onClose) {
        this.onClose = onClose;
    }
}