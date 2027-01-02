package ode.app.messenger.odemessengerapp.ui;

import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import ode.app.messenger.odemessengerapp.common.ChatMessage;
import javafx.scene.Node;

import javafx.scene.control.Label;

import java.util.Date;


public class IncomingMessageBubble extends MessageBubble{
    public IncomingMessageBubble(ChatMessage message){
        super(message);
    }

    @Override
    public Node render() {
        long time = System.currentTimeMillis();
        Date date = new Date(time);
        Label label = new Label(getMessage().getContent()+ "  " +date.getHours()+":"+date.getMinutes());

        label.setWrapText(true);
        label.setMaxWidth(350);

        label.setStyle(
                "-fx-background-color: #e5e7eb;" +
                        "-fx-text-fill: black;" +
                        "-fx-background-radius: 12;" +
                        "-fx-padding: 10;"
        );

        HBox container = new HBox(label);
        container.setAlignment(Pos.CENTER_LEFT);

        return container;
    }
}
