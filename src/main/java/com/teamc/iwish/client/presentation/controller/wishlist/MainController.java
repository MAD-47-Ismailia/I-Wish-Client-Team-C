/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package com.teamc.iwish.client.presentation.controller.wishlist;
import com.teamc.iwish.client.domain.repository.AuthRepository;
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
import javafx.stage.Modality;
import javafx.stage.Stage;


/**
 * FXML Controller class
 *
 * @author DAR_MR
 */
public class MainController implements Initializable {
         private Navigator navigator;
         private AuthRepository authRepository;
    public MainController(Navigator navigator, AuthRepository authRepository) {
    this.navigator = navigator;
    this.authRepository = authRepository;
}
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
    }    
    
    @FXML
    private void onAddWish(ActionEvent event) {
             try {
                 FXMLLoader loader = new FXMLLoader(
                         getClass().getResource("/com/teamc/iwish/client/wishList/AddWishDialog.fxml")
                 );
                 Parent root=loader.load();
                 AddWishDialogController controller = loader.getController();
                controller.setAuthRepository(authRepository);
                 Stage dialogStage= new Stage();
                 dialogStage.initModality(Modality.APPLICATION_MODAL);
                 Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                  dialogStage.initOwner(currentStage);
                  dialogStage.setScene(new Scene(root));
                  dialogStage.setTitle("Add New Wish Item");
                  dialogStage.showAndWait();
                  
                  
                 
             } catch (IOException ex) {
                 System.getLogger(MainController.class.getName()).log(System.Logger.Level.ERROR, (String) null, ex);
             }

    }
}
