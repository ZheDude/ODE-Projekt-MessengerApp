package ode.app.messenger.odemessengerserver;

import ode.app.messenger.odemessengerapp.common.ChatMessage;
import ode.app.messenger.odemessengerapp.common.MessageType;

public class MessageProcessor {
    private final ConnectionManager connectionManager;

    public MessageProcessor(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void process(ChatMessage message, ClientHandler sender) {
        if (message == null || message.getType() == null) {
            return;
        }
        switch (message.getType()) {
            case LOGIN -> handleLogin(message, sender);
            case CHAT_MESSAGE -> handleChatMessage(message, sender);
            case DISCONNECT -> sender.disconnect();
            case PONG -> handlePong(message, sender);
            default -> System.out.println("Unexpected Message Format");
        }
    }

    private void handleLogin(ChatMessage message, ClientHandler sender) {
        if (sender.getUserId() != null) return;
        String userId = message.getSenderId();
        String username = message.getContent();

        if (userId == null || username == null
                || userId.isBlank() || username.isBlank()) {
            return;
        }
        sender.login(sender.getUserId(), username);
        ChatMessage response = new ChatMessage(
                MessageType.LOGIN_SUCCESS,
                null,
                null,
                "SERVER",
                userId,
                "Login successful"
        );
        sender.sendMessage(response);
    }

    private void handlePong(ChatMessage message, ClientHandler sender) {
        sender.updateLastHeartbeat(System.nanoTime());
    }

    private void handleChatMessage(ChatMessage message, ClientHandler sender) {
        if (sender.getUserId() == null) {
            return;
        }

        if (message.getContent() == null
                || message.getContent().isBlank()
                || message.getConversationId() == null) {
            return;
        }

        System.out.println("Received ChatMessage: " + message);

        message.setSenderId(sender.getUserId());
        System.out.println(message);
        connectionManager.broadcast(message);
    }
}
