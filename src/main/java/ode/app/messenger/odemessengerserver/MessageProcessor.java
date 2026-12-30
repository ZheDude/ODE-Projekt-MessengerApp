package ode.app.messenger.odemessengerserver;

import ode.app.messenger.odemessengerapp.common.ChatMessage;
import ode.app.messenger.odemessengerapp.common.ConversationRepository;
import ode.app.messenger.odemessengerapp.common.MessageType;

import java.util.Set;
import java.util.UUID;

public class MessageProcessor {
    private final ConnectionManager connectionManager;
    private final ConversationRepository conversationRepository;

    public MessageProcessor(ConnectionManager connectionManager, ConversationRepository conversationRepository) {
        this.connectionManager = connectionManager;
        this.conversationRepository = conversationRepository;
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
        sender.login(userId, username);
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
        if (sender.getUserId() == null) { // User not logged in/authenticated
            System.out.println("Received CHAT_MESSAGE from unauthenticated user: " + sender.getSessionId());
            return;
        }

        if (message.getContent() == null
                || message.getContent().isBlank()
                || message.getConversationId() == null) {
            return;
        }

        Set<String> participants =
                conversationRepository.getParticipants(
                        message.getConversationId()
                );
        if (participants == null) {
            System.out.println("Unknown conversation.");
            return;
        }
        if (!participants.contains(sender.getUserId())) {
            System.out.println("User is not part of this conversation.");
            return;
        }

        System.out.println("Received ChatMessage: " + message);
        ChatMessage outgoing = new ChatMessage();
        outgoing.setType(MessageType.CHAT_MESSAGE);
        outgoing.setMessageId(UUID.randomUUID().toString());
        outgoing.setConversationId(message.getConversationId());
        outgoing.setSenderId(sender.getUserId());
        outgoing.setContent(message.getContent());
        outgoing.setTimestamp(System.currentTimeMillis());

        for (String participantId : participants) {
            if (!participantId.equals(sender.getUserId())) {
                ClientHandler recipient = connectionManager.getSessionByUserId(participantId);
                if (recipient != null) {
                    recipient.sendMessage(outgoing);
                }
            }
        }
        //connectionManager.broadcast(outgoing);
    }
}
