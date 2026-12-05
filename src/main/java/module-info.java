module com.teamc.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires java.base;

    opens com.teamc.iwish.client to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.wishlist to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.components to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.home to javafx.fxml;

    exports com.teamc.iwish.client;
    exports com.teamc.iwish.client.presentation.controller;
}
