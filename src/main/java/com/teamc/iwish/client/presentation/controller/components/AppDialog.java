/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author compumart stores
 */
package com.teamc.iwish.client.presentation.controller.components;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.stage.Window;

public class AppDialog {

    // Two buttons. Returns true only if the user clicks the yes button.
    public static boolean confirm(Window owner, String icon, String title, String message,
                                  String noText, String yesText, boolean danger) {
        return show(owner, icon, title, message, noText, yesText, danger);
    }

    // One OK button.
    public static void notice(Window owner, String icon, String title, String message) {
        show(owner, icon, title, message, null, "OK", false);
    }

    private static boolean show(Window owner, String icon, String title, String message,
                                String noText, String yesText, boolean danger) {
        try {
            Parent root = FXMLLoader.load(AppDialog.class.getResource(
                    "/com/teamc/iwish/client/components/AppDialog.fxml"));
            Label iconLabel = (Label) root.lookup("#iconLabel");
            iconLabel.setText(icon);
            if (icon.equals("💔")) {
                iconLabel.setStyle("-fx-text-fill: #D92D20;");
}            ((Label) root.lookup("#titleLabel")).setText(title);
            ((Label) root.lookup("#messageLabel")).setText(message);

            Button no = (Button) root.lookup("#noButton");
            Button yes = (Button) root.lookup("#yesButton");
            yes.setText(yesText);
            if (danger) yes.getStyleClass().add("danger");
            if (noText == null) {
                no.setVisible(false);
                no.setManaged(false);
            } else {
                no.setText(noText);
            }

            Stage dialog = new Stage();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initStyle(StageStyle.TRANSPARENT);
            Scene scene = new Scene(root);
            scene.setFill(Color.TRANSPARENT);
            dialog.setScene(scene);

            boolean[] confirmed = {false};
            no.setOnAction(e -> dialog.close());
            yes.setOnAction(e -> {
                confirmed[0] = true;
                dialog.close();
            });
            dialog.showAndWait();
            return confirmed[0];
        } catch (Exception ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR, message).showAndWait();   // fallback
            return false;
        }
    }
}