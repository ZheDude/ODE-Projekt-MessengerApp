package ode.app.messenger.odemessengerserver;

import ode.app.messenger.odemessengerapp.common.ChatMessage;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {

    private final ConcurrentHashMap
            <String /*sessionID*/, ClientHandler /*ClientHandler*/>
            sessions = new ConcurrentHashMap<>();

    public void addSession(ClientHandler handler) {
        sessions.put(handler.getSessionId(), handler);
    }

    public void removeSession(ClientHandler handler){
        sessions.remove(handler.getSessionId(), handler);
    }

    public ClientHandler getSession(String sessionId) {
        return sessions.get(sessionId);
    }

    public ClientHandler getSessionByUserId(String userId) {

        return sessions.values()
                .stream()
                .filter(handler ->
                        userId.equals(handler.getUserId()))
                .findFirst()
                .orElse(null);
    }

    public Collection<ClientHandler> getAllClients(){
        return sessions.values();
    }

    public void disconnectAll() {
        for (ClientHandler client : sessions.values()) {
            client.disconnect();
        }
        sessions.clear();
    }

    public void broadcast(ChatMessage message) {
        for (ClientHandler client : sessions.values()) {
            client.sendMessage(message);
        }
    }
}
