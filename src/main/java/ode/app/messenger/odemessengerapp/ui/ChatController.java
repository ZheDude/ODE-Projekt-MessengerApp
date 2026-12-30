package ode.app.messenger.odemessengerapp.ui;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import ode.app.messenger.odemessengerapp.MessengerConnections.MessageListener;
import ode.app.messenger.odemessengerapp.MessengerConnections.MessengerClient;
import ode.app.messenger.odemessengerapp.common.ChatMessage;
import ode.app.messenger.odemessengerapp.common.User;

public class ChatController {


    @FXML
    private ListView<String> chatList;

    @FXML
    private ScrollPane chatScrollPane;

    @FXML
    private VBox messageContainer;

    @FXML
    private TextField messageField;

    private MessengerClient messengerClient;

    public void initialize(){

        chatList.getItems().addAll("Max", "Lisa", "Tom");
        chatList.getSelectionModel().selectFirst();



    }

    @FXML
    public void sendMessage(){
        String content = messageField.getText();

        if (content.isBlank()){
            return;
        }

        ChatMessage message = messengerClient.sendMessage("conversation-001",content);

        if(message != null){
            MessageBubble ob1 = new OutgoingMessageBubble(message);
            messageContainer.getChildren().add(ob1.render());
            messageField.clear();
        }





    }
    public void receiveMessage(ChatMessage message){
        Platform.runLater(() -> {
            MessageBubble ib1 = new IncomingMessageBubble(message);
            messageContainer.getChildren().add(ib1.render());
        });
    }
    public void disconnect(){
        if (messengerClient != null){
            messengerClient.disconnect();
        }
    }
    public void connectUser(User user){
        messengerClient = new MessengerClient(user,"localhost",8081);
        messengerClient.setMessageListener(new MessageListener() {

            @Override
            public void onMessageReceived(ChatMessage message) {
                receiveMessage(message);
            }
        });
        Thread connectionThread = new Thread(new Runnable() {
            @Override
            public void run() {
                messengerClient.connect();
            }
        });        connectionThread.start();
    }
}
