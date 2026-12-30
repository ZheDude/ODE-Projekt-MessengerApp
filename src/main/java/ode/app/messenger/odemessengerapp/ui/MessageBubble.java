package ode.app.messenger.odemessengerapp.ui;

import ode.app.messenger.odemessengerapp.common.ChatMessage;
import javafx.scene.Node;

public abstract class MessageBubble {
    private final ChatMessage message;

    public MessageBubble(ChatMessage message){
        this.message = message;
    }

    public ChatMessage getMessage() {
        return message;
    }
    public abstract Node render();
}
