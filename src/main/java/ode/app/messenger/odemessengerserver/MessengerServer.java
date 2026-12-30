package ode.app.messenger.odemessengerserver;

import ode.app.messenger.odemessengerapp.common.ConversationRepository;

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

    private final HeartbeatScheduler heartbeatScheduler;

    private final ConversationRepository conversationRepository;

    private volatile boolean running = true;

    private MessengerServer(int port) {
        this.port = port;
        this.clientPool = Executors.newCachedThreadPool();
        this.connectionManager = new ConnectionManager();
        this.conversationRepository = new ConversationRepository();
        this.messageProcessor = new MessageProcessor(connectionManager, conversationRepository);
        this.fileWriter = new FileWriterService();
        this.heartbeatScheduler = new HeartbeatScheduler(connectionManager);
    }

    public void start() {
        heartbeatScheduler.start();
        try {
            serverSocket = new ServerSocket(port);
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
        heartbeatScheduler.shutdown();
    }

    static void main() {
        MessengerServer messengerServer = new MessengerServer(8081);
        messengerServer.start();
    }
}