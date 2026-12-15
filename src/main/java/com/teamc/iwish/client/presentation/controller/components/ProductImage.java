package com.teamc.iwish.client.presentation.controller.components;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class ProductImage {

    private static final Map<String, Image> images = new HashMap<>();

    public static void load(StackPane box, String url, double width, double height) {
        if (url == null || url.isBlank()) return;
        try {
            String key = url + "@" + width + "x" + height;
            Image picture = images.get(key);
            if (picture == null || picture.isError()) {
                // 0,0 = load at native resolution; we control display size via the ImageView instead
                picture = new Image(url, 0, 0, false, true, true);
                images.put(key, picture);
            }
            Node gift = box.getChildren().get(0);
            gift.visibleProperty().bind(
                    picture.errorProperty().or(picture.progressProperty().lessThan(1)));

            ImageView view = new ImageView(picture);
            view.setFitWidth(width);
            view.setFitHeight(height);
            view.setPreserveRatio(false); // stretch to fill, matches your box

            box.getChildren().add(view);
        } catch (IllegalArgumentException ex) {
            // bad address: keep the gift icon
        }
    }
}