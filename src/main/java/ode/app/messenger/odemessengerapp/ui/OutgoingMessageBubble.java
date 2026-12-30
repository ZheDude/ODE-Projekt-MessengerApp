package ode.app.messenger.odemessengerapp.ui;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import ode.app.messenger.odemessengerapp.common.ChatMessage;
import javafx.scene.Node;

import javafx.scene.control.Label;

public class OutgoingMessageBubble extends MessageBubble{

    public OutgoingMessageBubble(ChatMessage message){
        super(message);
    }
    @Override
    public Node render() {
        Label label = new Label(getMessage().getContent());

        label.setMaxWidth(350);

        label.setStyle(
                "-fx-background-color: #2563eb;" +
                        "-fx-text-fill: white;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;"
        );

        HBox container = new HBox(label);
        container.setAlignment(Pos.CENTER_RIGHT);

        return container;
    }
}
