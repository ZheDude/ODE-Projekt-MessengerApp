package ode.app.messenger.odemessengerserver;

import ode.app.messenger.odemessengerapp.common.ChatMessage;
import ode.app.messenger.odemessengerapp.common.MessageType;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class HeartbeatScheduler {
    private final ConnectionManager connectionManager;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private static final long PING_INTERVAL = 5;
    private static final long TIMEOUT = 15;

    public HeartbeatScheduler(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public void start() {
        scheduler.scheduleAtFixedRate(
                this::checkConnections,
                0,
                PING_INTERVAL,
                TimeUnit.SECONDS
        );
    }

    private void checkConnections() {
        for (ClientHandler client : connectionManager.getAllClients()) {
            long now = System.nanoTime();
            long elapsed = now - client.getLastHeartbeat();
            if (elapsed > TimeUnit.SECONDS.toNanos(TIMEOUT)) {
                client.disconnect();
                continue;
            }

            ChatMessage ping = new ChatMessage(MessageType.PING, "SERVER", "ping", "SERVER", client.getUserId(), "ping");
            client.sendMessage(ping);
            //System.out.println("Sent Ping to client: " + client.getSessionId());
        }
    }

    public void shutdown(){
        scheduler.shutdownNow();
    }
}
