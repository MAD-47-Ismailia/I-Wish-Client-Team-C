module com.teamc.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.net.http;

    opens com.teamc.iwish.client to javafx.fxml;
    exports com.teamc.iwish.client;
}
