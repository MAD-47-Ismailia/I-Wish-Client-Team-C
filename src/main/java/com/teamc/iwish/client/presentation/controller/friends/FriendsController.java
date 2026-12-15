/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author MGamal
 */
package com.teamc.iwish.client.presentation.controller.friends;

import com.teamc.iwish.client.data.remote.FriendRepositoryImpl;
import com.teamc.iwish.client.domain.entity.CurrentUser;
import com.teamc.iwish.client.domain.entity.FriendRequest;
import com.teamc.iwish.client.domain.entity.UserSearchResult;
import com.teamc.iwish.client.domain.repository.FriendRepository;
import com.teamc.iwish.client.presentation.controller.components.AppDialog;
import com.teamc.iwish.client.presentation.navigation.NavigationRoutes;
import com.teamc.iwish.client.presentation.navigation.Navigator;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class FriendsController {

   
     @FXML private VBox requestsBox;
    @FXML private VBox emptyRequests;
    @FXML private VBox emptyPeople;
    @FXML private VBox peopleBox;
    @FXML private Label requestsBadge;
    @FXML private Label railBadge;
    @FXML private Label peopleCount;
    @FXML private Label messageLabel;
    @FXML private TextField searchField;

    private static final String[] AVATAR_COLORS =
            {"fr-av-pink", "fr-av-yellow", "fr-av-green", "fr-av-blue", "fr-av-purple", "fr-av-rose"};

    private final FriendRepository friendRepository = new FriendRepositoryImpl();
    private final Navigator navigator;
    private int userId;

    public FriendsController() { this(null); }

    public FriendsController(Navigator navigator) { this.navigator = navigator; }

    @FXML
    private void initialize() {
        userId = CurrentUser.getId();
        if (userId <= 0) {
            messageLabel.setText("Please log in to find friends.");
            return;
        }
        // every change in the search box reloads the list
        searchField.textProperty().addListener((obs, oldText, newText) -> loadPeople(newText));
        loadRequests();
        loadPeople("");
    }

    // ---------- loading ----------

    private void loadRequests() {
        background(() -> friendRepository.getIncomingRequests(userId), this::showRequests);
    }

    private void loadPeople(String query) {
        background(() -> friendRepository.searchUsers(userId, query), this::showPeople);
    }

    // ---------- showing ----------

    private void showRequests(List<FriendRequest> requests) {
        requestsBox.getChildren().clear();
        for (FriendRequest request : requests) {
            requestsBox.getChildren().add(createRequestCard(request));
        }
        boolean none = requests.isEmpty();
        emptyRequests.setVisible(none);
        emptyRequests.setManaged(none);

        String count = String.valueOf(requests.size());
        requestsBadge.setText(count);
        railBadge.setText(count);
        requestsBadge.setVisible(!none);
        requestsBadge.setManaged(!none);
        railBadge.setVisible(!none);
    }

    private void showPeople(List<UserSearchResult> people) {
        peopleBox.getChildren().clear();
        int shown = 0;
        for (UserSearchResult person : people) {
            if (person.getId() == userId) continue;      // never list myself
            peopleBox.getChildren().add(createPersonRow(person));
            shown++;
        }
        emptyPeople.setVisible(shown == 0);
        emptyPeople.setManaged(shown == 0);
        peopleCount.setText(shown + (shown == 1 ? " person" : " people") + " available");
    }

    // ---------- building the rows ----------

    private VBox createRequestCard(FriendRequest request) {
        VBox who = new VBox(2,
                label(request.getSenderUsername(), "fr-name"),
                label("Wants to be your friend", "fr-handle"));
        HBox top = new HBox(14, avatar(initials(request.getSenderUsername()), request.getSenderId()), who);
        top.setAlignment(Pos.CENTER_LEFT);

        Button accept = button("Accept", "fr-accept-btn");
        Button decline = button("Decline", "fr-decline-btn");
        accept.setMaxWidth(Double.MAX_VALUE);
        decline.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(accept, Priority.ALWAYS);
        HBox.setHgrow(decline, Priority.ALWAYS);
        accept.setOnAction(e -> answer(request, "accepted"));
        decline.setOnAction(e -> answer(request, "declined"));

        VBox card = new VBox(14, top, new HBox(12, accept, decline));
        card.getStyleClass().add("fr-request");
        return card;
    }

    private HBox createPersonRow(UserSearchResult person) {
        VBox who = new VBox(2,
                label(person.getFullName(), "fr-name"),
                label(person.getUsername() == null ? "no username yet" : "@" + person.getUsername(), "fr-handle"));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox row = new HBox(16, avatar(initials(person.getFullName()), person.getId()),
                who, spacer, actionButton(person));
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("fr-person");
        return row;
    }

    // the button depends on friendship_status (null, pending, accepted, declined)
    private Node actionButton(UserSearchResult person) {
        if (person.getUsername() == null) {      // requests are sent by username
            Button noName = button("No username", "fr-pending-btn");
            noName.setDisable(true);
            noName.setMinWidth(114);
            return noName;
        }
        String status = person.getFriendshipStatus();
        Button button;
        if ("accepted".equals(status)) {
            button = button("Friends ✓", "fr-friends-btn");
            button.setDisable(true);
        } else if ("pending".equals(status)) {
            boolean sentByMe = person.getFriendshipSenderId() != null
                    && person.getFriendshipSenderId() == userId;
            if (sentByMe) {                // keep Pending, and add a Cancel button beside it
                Button pending = button("Pending", "fr-pending-btn");
                pending.setMinWidth(114);
                Button cancelButton = button("Cancel", "fr-decline-btn");
                cancelButton.setOnAction(e -> cancel(person));
                HBox both = new HBox(8, pending, cancelButton);
                both.setAlignment(Pos.CENTER_RIGHT);
                return both;
            }
            button = button("Requested you", "fr-pending-btn");
        } else {                       // no relationship, or declined
            button = button("Add", "fr-add-btn");
            button.setOnAction(e -> add(person));
        }
        button.setMinWidth(114);
        return button;
    }

    // ---------- actions ----------

    private void add(UserSearchResult person) {
        messageLabel.setText("");
        background(() -> {
            friendRepository.sendRequest(userId, person.getUsername());
            return true;
        }, done -> {
            loadPeople(searchField.getText());          // the button turns into Pending behind the dialog
            AppDialog.notice(searchField.getScene().getWindow(), "💌", "Request sent!",
                    "Your request is on its way to @" + person.getUsername()
                    + ". We'll let you know when they respond.");
        });
    }

    private void cancel(UserSearchResult person) {
        boolean yes = AppDialog.confirm(
                searchField.getScene().getWindow(),
                "↩️",
                "Cancel request?",
                "Are you sure you want to cancel your request to @" + person.getUsername()
                + "? You can send it again anytime.",
                "Keep it",
                "Yes, cancel",
                false);
        if (!yes) return;

        messageLabel.setText("");
        background(() -> {
            friendRepository.cancelRequest(userId, person.getId());
            return true;
        }, done -> {
            loadPeople(searchField.getText());          // the button turns back into Add
            AppDialog.notice(searchField.getScene().getWindow(), "✅", "Request cancelled",
                    "Your request to @" + person.getUsername() + " was cancelled.");
        });
    }

    private void answer(FriendRequest request, String decision) {
        messageLabel.setText("");
        background(() -> {
            friendRepository.answerRequest(request.getId(), userId, decision);
            return true;
        }, done -> {
            loadRequests();
            loadPeople(searchField.getText());
            boolean accepted = decision.equals("accepted");
            AppDialog.notice(searchField.getScene().getWindow(),
                    accepted ? "🎉" : "👋",
                    accepted ? "You're now friends!" : "Request declined",
                    accepted ? "You and @" + request.getSenderUsername() + " are friends now."
                             : "You declined @" + request.getSenderUsername() + "'s request.");
        });
    }

    // ---------- helpers ----------

    // runs work off the UI thread, then hands the result to the UI thread
    private <T> void background(Supplier<T> work, Consumer<T> onSuccess) {
        Thread thread = new Thread(() -> {
            try {
                T result = work.get();
                Platform.runLater(() -> onSuccess.accept(result));
            } catch (RuntimeException ex) {
                System.err.println("Friends call failed: " + ex);
                String text = ex.getMessage() == null ? "Please try again." : ex.getMessage();
                Platform.runLater(() -> AppDialog.notice(
                        searchField.getScene().getWindow(), "😕", "Something went wrong", text));
            }
        });
        thread.setDaemon(true);
        thread.start();
    }

    private StackPane avatar(String text, int id) {
        StackPane avatar = new StackPane(label(text, "fr-avatar-text"));
        avatar.getStyleClass().addAll("fr-avatar", AVATAR_COLORS[id % AVATAR_COLORS.length]);
        return avatar;
    }

    private String initials(String text) {
        if (text == null || text.isBlank()) return "?";
        String clean = text.trim();
        String[] parts = clean.split("\\s+");
        String result = parts.length > 1
                ? parts[0].substring(0, 1) + parts[parts.length - 1].substring(0, 1)
                : clean.substring(0, Math.min(2, clean.length()));
        return result.toUpperCase();
    }

    private Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    private Button button(String text, String style) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        return button;
    }

    // ---------- navigation ----------

    @FXML private void goHome()          { go(NavigationRoutes.HomePage); }
    @FXML private void goChat()          { go(NavigationRoutes.ChatPage); }
    @FXML private void goNotifications() { go(NavigationRoutes.NotificationPage); }
    @FXML private void goProfile()       { go("profile/Profile"); }

    private void go(String route) {
        if (navigator != null) navigator.navigateTo(route);
    }
}