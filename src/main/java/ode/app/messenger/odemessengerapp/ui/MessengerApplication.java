package ode.app.messenger.odemessengerapp.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import ode.app.messenger.odemessengerapp.common.User;

import java.io.IOException;

public class MessengerApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        User max = new User("userid-01","Max");
        User lisa = new User("userid-02","lisa");

        openChatWindow(stage,max);
        Stage stage2 = new Stage();
        openChatWindow(stage2,lisa);

    }
    private void openChatWindow(Stage stage, User user) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/ode/app/messenger/odemessengerapp/chat-view.fxml")
        );


        Scene scene = new Scene(loader.load(), 900, 600);
        ChatController controller = loader.getController();

        controller.connectUser(user);
        stage.setTitle("ODE Messenger - " + user.getUsername());
        stage.setScene(scene);
        stage.show();

        stage.setOnCloseRequest(event -> controller.disconnect());    }
}
