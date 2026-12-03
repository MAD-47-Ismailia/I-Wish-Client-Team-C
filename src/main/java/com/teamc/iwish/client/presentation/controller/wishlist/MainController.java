/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.wishlist;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;


/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class MainController implements Initializable {
         private Navigator navigator;
    public MainController(Navigator navigator) {
        this.navigator = navigator;
    }
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @FXML
    private void onAddWish(ActionEvent event) {
 FXMLLoader loader = new FXMLLoader(getClass().getResource( "/com/teamc/iwish/client/wishList/AddWishDialog.fxml" ));
}
