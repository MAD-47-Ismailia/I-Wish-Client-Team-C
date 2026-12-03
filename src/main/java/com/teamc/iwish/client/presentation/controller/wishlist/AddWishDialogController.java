/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.wishlist;

import java.net.URL;
import java.util.ResourceBundle;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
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
    @FXML private TextField categoryField;
    @FXML private TextField reasonField;
    @FXML private Button cancelButton;
    @FXML private Button saveButton;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // هنا هتملي galleryPane بالمنتجات (دامي دلوقتي، وبعدين من الداتابيز)
    }

    @FXML
    private void onBrowse(MouseEvent event) {
        
    }

    @FXML
    private void onSave(ActionEvent event) {
      
    }

    @FXML
    private void onCancel(ActionEvent event) {
        Platform.exit();
    }
}
