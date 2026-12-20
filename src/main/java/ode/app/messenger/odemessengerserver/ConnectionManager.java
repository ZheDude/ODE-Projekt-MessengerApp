package ode.app.messenger.odemessengerserver;

import java.util.Collection;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {

    private final ConcurrentHashMap
            <String /*clientID*/, ClientHandler /*ClientHandler*/>
            clients = new ConcurrentHashMap<>();

    public void addClient(ClientHandler handler) {
        clients.put(handler.getClientId(), handler);
    }

    public void removeClient(String userID, ClientHandler handler){
        clients.remove(handler.getClientId(), handler);
    }

    public Collection<ClientHandler> getAllClients(){
        return clients.values();
    }

    public void disconnectAll() {
        for (ClientHandler client : clients.values()) {
            client.disconnect();
        }
        clients.clear();
    }
}
