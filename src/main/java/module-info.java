module com.teamc.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;
    requires com.google.gson;

    opens com.teamc.iwish.client to javafx.fxml;
    opens com.teamc.iwish.client.domain.entity to com.google.gson;

    exports com.teamc.iwish.client;
}
