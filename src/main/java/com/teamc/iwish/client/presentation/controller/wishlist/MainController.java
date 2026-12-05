/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.wishlist;
import com.teamc.iwish.client.domain.repository.AuthRepository;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;


/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class MainController implements Initializable {
         private Navigator navigator;
         private WishListRepository wishListRepository;
    public MainController(Navigator navigator, WishListRepository wishListRepository) {
    this.navigator = navigator;
    this.wishListRepository = wishListRepository;
}
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @FXML

private void onAddWish(ActionEvent event) {
    try {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/teamc/iwish/client/wishList/AddWishDialog.fxml"));
        Parent dialog = loader.load();
        ((Region) dialog).setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);

        AddWishDialogController controller = loader.getController();
        controller.setWishListRepository(wishListRepository);

        StackPane root = (StackPane) ((Node) event.getSource()).getScene().getRoot();
        StackPane overlay = new StackPane(dialog);
        overlay.setStyle("-fx-background-color: rgba(43, 27, 23, 0.55);");

        controller.setOnClose(() -> root.getChildren().remove(overlay));
        root.getChildren().add(overlay);
    } catch (IOException ex) {
        System.getLogger(MainController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
    }
}
}
