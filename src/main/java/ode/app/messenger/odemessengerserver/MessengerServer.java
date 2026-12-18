package ode.app.messenger.odemessengerserver;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

class MessengerServer {
    private final int port;
    private ServerSocket serverSocket;

    private final ExecutorService clientPool;

    private final ConnectionManager connectionManager;

    private final MessageProcessor messageProcessor;

    private final FileWriterService fileWriter;

    private volatile boolean running = true;

    private MessengerServer(int port) {
        this.port = port;
        this.clientPool = Executors.newCachedThreadPool();
        this.connectionManager = new ConnectionManager();
        this.messageProcessor = new MessageProcessor(connectionManager);
        this.fileWriter = new FileWriterService();
    }

    public void start() {
        try {
            serverSocket = new ServerSocket(this.port);
            System.out.println("Server gestartet auf Port " + port);

            while (running) {
                Socket socket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(socket, connectionManager, messageProcessor, fileWriter);

                clientPool.submit(clientHandler);
            }


        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            shutdown();
        }
    }

    public void shutdown() {
        running = false;

        try {
            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            System.err.println(e.getMessage());
        }

        connectionManager.disconnectAll();
        clientPool.shutdownNow();
        fileWriter.shutdown();
    }

    static void main() {
        MessengerServer messengerServer = new MessengerServer(8081);
        messengerServer.start();
    }
}