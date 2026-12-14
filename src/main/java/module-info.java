module com.teamc.iwish.client {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.media;
    requires java.net.http;
    requires com.google.gson;
    requires org.java_websocket;
    requires java.base;
  

    opens com.teamc.iwish.client to javafx.fxml;
    opens com.teamc.iwish.client.domain.entity to com.google.gson;
    opens com.teamc.iwish.client.presentation.controller.chat to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.friends to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.notification to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.profile to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.wishlist to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.components to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.home to javafx.fxml;
    opens com.teamc.iwish.client.presentation.controller.auth to javafx.fxml;
   

    opens com.teamc.iwish.client.data.remote.request to com.google.gson;
    //opens com.teamc.iwish.client.domain.entity to com.google.gson;
    
    exports com.teamc.iwish.client;
   
}