package ode.app.messenger.odemessengerapp.MessengerConnections;

import ode.app.messenger.odemessengerapp.common.ChatMessage;

public interface MessageListener {
    void onMessageReceived(ChatMessage message);
}
