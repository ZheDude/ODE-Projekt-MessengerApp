package ode.app.messenger.odemessengerserver;

import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {

    private final ConcurrentHashMap
            <String /*userID*/, ClientHandler /*ClientHandler*/>
            clients = new ConcurrentHashMap<>();

    public void addClient(String userID, ClientHandler handler) {
        clients.put(userID, handler);
    }

    public void removeClient(String userID, ClientHandler handler){
        clients.remove(userID, handler);
    }

    public void disconnectAll() {
        for (ClientHandler client : clients.values()) {
            client.disconnect();
        }
        clients.clear();
    }
}
