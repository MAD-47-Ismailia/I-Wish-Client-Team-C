package com.teamc.iwish.client;

import com.google.gson.Gson;
import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.data.remote.JsonUtil;
import com.teamc.iwish.client.domain.entity.Product;
import com.teamc.iwish.client.domain.entity.User;
import com.teamc.iwish.client.domain.entity.WishList;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 *
 * @author MGamal
 */
public class TestController {

    @FXML private Label resultLabel;
    @FXML private TextField userIdField;
    @FXML private TextField productIdField;
    @FXML private TextField usernameField;

    private ApiClient apiClient = new ApiClient(new ConnectionManager());
    
    private Navigator navigator;

     public void setNavigator(Navigator navigator) {
    this.navigator = navigator;
}

    @FXML
    private void switchToPrimary() throws IOException {
//        App.setRoot("primary");
    navigator.navigateTo("primary");

    }

    @FXML
    private void onTest() {
        ApiResponse res = apiClient.get("/USER");
        resultLabel.setText(res.toString());
    }

    @FXML
    private void loadUsers() throws Exception {
        String body = apiClient.get("/users").getBody();
        List<User> users = JsonUtil.toList(body, User.class);

        String message = "";
        for (User u : users) {
            message += u.getId() + ". " + u.getFullName() + " - " + u.getEmail() + "\n";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText("Users");
        alert.show();
    }

    @FXML
    private void addUser() throws Exception {
        User newUser = new User(3, "HELLO", "hellousr", "hello@iwish.com");
        String json = new Gson().toJson(newUser);
        ApiResponse response = apiClient.post("/users", json);

        String message;
        if (response.isSuccess()) {
            message = "User added successfully (status " + response.getStatusCode() + ")";
        } else {
            message = "Failed: " + response.getError() + " | " + response.getBody();
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText("Add User");
        alert.show();
    }

    @FXML
    private void loadProducts() throws Exception {
        String body = apiClient.get("/products").getBody();
        List<Product> products = JsonUtil.toList(body, Product.class);

        String message = "";
        for (Product p : products) {
            message += p.getId() + ". " + p.getName() + " - " + p.getPrice() + " EGP\n";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText("Products");
        alert.show();
    }

    @FXML
    private void loadWishlist() throws Exception {
        String body = apiClient.get("/wishlist").getBody();
        List<Map> wishlist = JsonUtil.toList(body, Map.class);

        String message = "";
        for (Map item : wishlist) {
            message += "user " + item.get("full_name") + " -> product " + item.get("product_name") + "\n";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText("Wishlist");
        alert.show();
    }

    @FXML
    private void addToWishlist() {
        int userId = Integer.parseInt(userIdField.getText().trim());
        int productId = Integer.parseInt(productIdField.getText().trim());

        WishList item = new WishList(userId, productId);
        String json = new Gson().toJson(item);
        ApiResponse response = apiClient.post("/wishlist", json);

        if (response.isSuccess()) {
            resultLabel.setText("Added to wishlist");
        } else {
            resultLabel.setText("Failed: " + response.getError() + " | " + response.getBody());
        }
    }

    @FXML
    private void searchByUsername() throws Exception {
        String username = usernameField.getText().trim();
        String body = apiClient.get("/wishlist?username=" + username).getBody();
        List<Product> products = JsonUtil.toList(body, Product.class);

        String message = "";
        for (Product p : products) {
            message += p.getName() + " - " + p.getPrice() + " EGP\n";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText("Wishlist of " + username);
        alert.show();
    }
    @FXML
    private void searchById() throws Exception {
        String id = userIdField.getText().trim();
        String body = apiClient.get("/wishlist?userId=" + id).getBody();
        List<Product> products = JsonUtil.toList(body, Product.class);

        String message = "";
        for (Product p : products) {
            message += p.getName() + " - " + p.getPrice() + " EGP\n";
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION, message);
        alert.setHeaderText("Wishlist of user " + id);
        alert.show();
}

}