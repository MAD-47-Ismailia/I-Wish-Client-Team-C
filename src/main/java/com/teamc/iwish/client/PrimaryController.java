package com.teamc.iwish.client;


import java.io.IOException;
import javafx.fxml.FXML;
import com.teamc.iwish.client.data.remote.ApiClient;
import com.teamc.iwish.client.data.remote.ApiResponse;
import javafx.scene.control.Label;
public class PrimaryController {

    
    
        
    @FXML private Label resultLabel;

    @FXML
    private void onTest() {
        ApiClient api = new ApiClient();
        ApiResponse res = api.get("/USER");
        resultLabel.setText(res.toString());
    }
    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }
}
