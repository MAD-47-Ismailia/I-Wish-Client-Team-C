package com.teamc.iwish.client.presentation.controller.components;

import java.util.HashMap;
import java.util.Map;
import javafx.scene.Node;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

public class ProductImage {

    // url + size -> picture already loaded, so it is never downloaded twice
    private static final Map<String, Image> images = new HashMap<>();

    public static void load(StackPane box, String url, double size) {
        if (url == null || url.isBlank()) return;
        try {
            String key = url + "@" + size;
            Image picture = images.get(key);
            if (picture == null || picture.isError()) {      // retry failed ones
                picture = new Image(url, size, size, true, true, true);
                images.put(key, picture);
            }
            Node gift = box.getChildren().get(0);            // 🎁 shows until the picture is ready
            gift.visibleProperty().bind(
                    picture.errorProperty().or(picture.progressProperty().lessThan(1)));
            box.getChildren().add(new ImageView(picture));
        } catch (IllegalArgumentException ex) {
            // bad address: keep the gift icon
        }
    }
}