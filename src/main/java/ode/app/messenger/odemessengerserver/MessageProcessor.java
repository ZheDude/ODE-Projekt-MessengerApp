package ode.app.messenger.odemessengerserver;

import ode.app.messenger.odemessengerapp.common.ChatMessage;

public class MessageProcessor {
    private final ConnectionManager connectionManager;
    public MessageProcessor(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void process(ChatMessage message, ClientHandler sender) {
        if (message == null || message.getType() == null) {
            return;
        }
        switch (message.getType()){
            case CHAT_MESSAGE -> handleChatMessage(message, sender);
            case DISCONNECT -> sender.disconnect();
            case PONG -> handlePong(message, sender);
            default -> System.out.println("Unexpected Message Format");
        }
    }

    private void handlePong(ChatMessage message, ClientHandler sender) {
        System.out.println("Recieved Message: " + message);
        sender.updateLastHeartbeat(System.nanoTime());
    }

    private void handleChatMessage(ChatMessage message, ClientHandler sender) {
        System.out.println(message.toString() + " " + sender.toString());
    }
}
