package com.teamc.iwish.client.presentation.controller;

import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.data.remote.clients.ApiClient;
import com.teamc.iwish.client.data.remote.clients.ApiResponse;
import com.teamc.iwish.client.data.remote.JsonUtil;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.entity.User;
import com.teamc.iwish.client.domain.entity.WishItem;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.text.DecimalFormat;
import java.util.List;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import com.teamc.iwish.client.data.remote.WishListRepositoryImpl;
import com.teamc.iwish.client.domain.repository.WishListRepository;
import com.teamc.iwish.client.presentation.controller.components.AppDialog;
import com.teamc.iwish.client.presentation.controller.wishlist.AddWishDialogController;
import javafx.fxml.FXMLLoader;
import javafx.scene.*;
import javafx.stage.*;
import com.teamc.iwish.client.presentation.controller.components.ProductImage;
import java.util.HashMap;
import java.util.Map;

public class ProfileController {

    @FXML private GridPane wishGrid;
    @FXML private Label friendsHint;
    @FXML private Label friendsPointer;
    @FXML private VBox emptyState;
    @FXML private Label wishCountLabel;
    @FXML private Label messageLabel;
    @FXML private Label nameLabel;
    @FXML private Label usernameLabel;
    @FXML private Label avatarLabel;
    @FXML private Label railAvatarLabel;
    @FXML private Label friendsCountLabel;
    private static Integer cachedFriends = null;
    private static int cachedFor = -1;
    private static User cachedUser = null;

    private final ApiClient apiClient = new ApiClient(new ConnectionManager());
    private final DecimalFormat money = new DecimalFormat("$#,##0.##");
    private final Navigator navigator;

    public ProfileController() { this(null, null); }

    public ProfileController(Navigator navigator, WishListRepository wishListRepository) { 
        this.navigator = navigator;
    }
    private static final Map<Integer, String> memSavPerUsrWishes = new HashMap<>();

     @FXML
    private void initialize() {
        startHintAnimation();
        int userId = CurrentUser.getId();
        if (userId <= 0) {
            messageLabel.setText("Please log in to see your wishlist.");
            return;
        }

        String saved = memSavPerUsrWishes.get(userId);
        if (saved != null) {
            renderWishes(saved);
        } else {
            messageLabel.setText("Loading...");
        }

        if (cachedFriends != null && cachedFor == userId) friendsCountLabel.setText(String.valueOf(cachedFriends));
        Thread wishThread = new Thread(() -> {
            ApiResponse wishes = apiClient.get("/wishlist?userId=" + userId);
            Platform.runLater(() -> {
                if (wishes.isSuccess()) {
                    memSavPerUsrWishes.put(userId, wishes.getBody());
                    renderWishes(wishes.getBody());
                } else {
                    messageLabel.setText(wishes.getError());
                }
            });
        });
        wishThread.setDaemon(true);
        wishThread.start();

        if (cachedUser != null && cachedUser.getId() == userId) applyUser(cachedUser);
        Thread userThread = new Thread(() -> {
            ApiResponse users = apiClient.get("/users");
            Platform.runLater(() -> showUser(users, userId));
        });
        userThread.setDaemon(true);
        userThread.start();
        
        Thread friendsThread = new Thread(() -> {
            ApiResponse friends = apiClient.get("/friends?userId=" + userId);
            Platform.runLater(() -> {
                if (friends.isSuccess()) {
                    List<User> friendList = JsonUtil.toList(friends.getBody(), User.class);
                    cachedFriends = friendList.size();
                    cachedFor = userId;
                    friendsCountLabel.setText(String.valueOf(friendList.size()));
                }
                // on failure, leave it as "-" — same quiet-fail pattern as showUser()
            });
        });
        friendsThread.setDaemon(true);
        friendsThread.start();
    }
    
    

    private void applyUser(User user) {
        nameLabel.setText(user.getFullName());
        usernameLabel.setText("@" + user.getUsername());
        String initials = initials(user.getFullName());
        avatarLabel.setText(initials);
        railAvatarLabel.setText(initials);
    }

    private void showUser(ApiResponse response, int userId) {
        if (!response.isSuccess()) return;
        try {
            for (User user : JsonUtil.toList(response.getBody(), User.class)) {
                if (user.getId() == userId) {
                    cachedUser = user;
                    applyUser(user);
                }
            }
        } catch (RuntimeException ex) {
            System.err.println("Could not read users: " + ex.getMessage());
        }
    }

       private void renderWishes(String body) {
        try {
            List<WishItem> wishes = JsonUtil.toList(body, WishItem.class);

            messageLabel.setText("");
            wishCountLabel.setText(String.valueOf(wishes.size()));
            emptyState.setVisible(wishes.isEmpty());
            emptyState.setManaged(wishes.isEmpty());

            wishGrid.getChildren().clear();
            for (int i = 0; i < wishes.size(); i++) {
                wishGrid.add(createCard(wishes.get(i)), i % 2, i / 2);
            }
        } catch (RuntimeException ex) {
            messageLabel.setText("Could not read your wishlist.");
        }
    }

    private String initials(String fullName) {
        if (fullName == null || fullName.isBlank()) return "?";
        String[] parts = fullName.trim().split("\\s+");
        String result = parts[0].substring(0, 1);
        if (parts.length > 1) result += parts[parts.length - 1].substring(0, 1);
        return result.toUpperCase();
    }

    private HBox createCard(WishItem wish) {
        StackPane image = new StackPane(label("🎁", "wish-icon"));
        image.getStyleClass().add("wish-image");
//        ProductImage.load(image, wish.getImageUrl(), 130);
          ProductImage.load(image, wish.getImageUrl(), 130, 130);

        Label name = label(wish.getName(), "wish-name");
        name.setWrapText(true);
        name.setMinHeight(50);

        double progress = wish.getPrice() > 0 ? wish.getRaised() / wish.getPrice() : 0;
        ProgressBar bar = new ProgressBar(Math.max(0.04, Math.min(1, progress)));
        bar.getStyleClass().add("mini-progress");
        bar.setPrefWidth(248);

        String status = wish.getRaised() == 0
                ? "Nobody has chipped in yet"
                : money.format(wish.getRaised()) + " raised • "
                  + money.format(Math.max(0, wish.getPrice() - wish.getRaised())) + " to go";

        Button remove = new Button("Remove");
        remove.getStyleClass().add("remove-btn");
        remove.setPrefWidth(119);
        remove.setDisable(wish.getRaised() > 0);
        remove.setOnAction(e -> {
            if (confirmRemove()) {
                removeWish(wish);
            }
        });
        HBox buttons = new HBox(12, remove);

        VBox details = new VBox(10, name,
                label(money.format(wish.getPrice()), "mini-percent"),
                bar,
                label(status, "panel-text"),
                buttons);
        details.setPrefWidth(248);

        HBox card = new HBox(20, image, details);
        card.getStyleClass().add("wish-item");
        card.setPrefSize(458, 273);
        return card;
    }

    private Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private Button disabledButton(String text, String style, double width) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        button.setPrefSize(width, 54);
        button.setDisable(true);
        return button;
    }

    @FXML private void goHome()          { go(NavigationRoutes.HomePage); }
    @FXML private void goChat()          { go(NavigationRoutes.ChatPage); }
    @FXML private void goNotifications() { go(NavigationRoutes.NotificationPage); }
    @FXML private void goFriends() { go(NavigationRoutes.FriendsPage); }
    @FXML private void goMyFriends() { go(NavigationRoutes.MyFriendsPage); }
    @FXML
    private void logout() {
        if (confirmLogout()) {
            CurrentUser.setId(0);
            go(NavigationRoutes.Signup);
        }
    }
    private void go(String route) {
        if (navigator != null) navigator.navigateTo(route);
    }
        @FXML
    private void openAddWish() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/teamc/iwish/client/" + NavigationRoutes.wishlistDialog + ".fxml"));
            Parent root = loader.load();

            AddWishDialogController controller = loader.getController();
            controller.setUserId(CurrentUser.getId());
            controller.setWishListRepository(new WishListRepositoryImpl(apiClient));

            Stage dialog = new Stage();
            dialog.initOwner(wishGrid.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.initStyle(StageStyle.TRANSPARENT);
            Scene scene = new Scene(root);
            scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
            dialog.setScene(scene);
            controller.setOnClose(dialog::close);
            dialog.showAndWait();

            initialize();
        } catch (Exception ex) {
            ex.printStackTrace();
            messageLabel.setText("Could not open Add Wish: " + ex.getMessage());
        }
    }
    
        private boolean confirmRemove() {
        return AppDialog.confirm(wishGrid.getScene().getWindow(), "🗑", "Remove This Wish?",
                "Are you sure you want to remove this item from your wishlist?",
                "Keep It", "Yes, Remove", true);
    }

    private void removeWish(WishItem wish) {
        int userId = CurrentUser.getId();
        String path = "/wishlist?userId=" + userId + "&productId=" + wish.getId();
        Thread worker = new Thread(() -> {
            ApiResponse response = apiClient.delete(path);
            Platform.runLater(() -> {
                if (response.isSuccess()) {
                    initialize();
                } else {
                    messageLabel.setText("Could not remove: " + response.getBody());
                }
            });
        });
        worker.setDaemon(true);
        worker.start();
    }
        private boolean confirmLogout() {
        return AppDialog.confirm(wishGrid.getScene().getWindow(), "👋", "Log Out?",
                "Are you sure you want to log out of your account?",
                "Stay", "Yes, Log Out", true);
    }

    private void startHintAnimation() {
        javafx.animation.TranslateTransition bob =
                new javafx.animation.TranslateTransition(javafx.util.Duration.seconds(1), friendsPointer);
        bob.setByY(-6);
        bob.setCycleCount(javafx.animation.Animation.INDEFINITE);
        bob.setAutoReverse(true);
        bob.play();

        javafx.animation.FadeTransition fade =
                new javafx.animation.FadeTransition(javafx.util.Duration.seconds(1), friendsPointer);
        fade.setFromValue(0.55);
        fade.setToValue(1.0);
        fade.setCycleCount(javafx.animation.Animation.INDEFINITE);
        fade.setAutoReverse(true);
        fade.play();
    }
}