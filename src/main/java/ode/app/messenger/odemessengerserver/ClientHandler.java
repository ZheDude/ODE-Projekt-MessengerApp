package ode.app.messenger.odemessengerserver;

import ode.app.messenger.odemessengerapp.common.ChatMessage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.UUID;

/**
 * @author mehmet
 * This Class gets used to create a Thread/Service per connected Client.
 * */
public class ClientHandler implements Runnable{
    private static final int MAX_MESSAGE_SIZE = 64 * 1024;

    private final Socket socket;
    private final ConnectionManager connectionManager;
    private final MessageProcessor messageProcessor;
    private final FileWriterService fileWriter;
    private final DataInputStream input;
    private final DataOutputStream output;

    private volatile boolean running = true;
    private volatile long lastHeartbeat;

    private final String clientId = UUID.randomUUID().toString();

    public ClientHandler(Socket socket,
                         ConnectionManager connectionManager,
                         MessageProcessor messageProcessor,
                         FileWriterService fileWriter) throws IOException {
        this.socket = socket;
        this.connectionManager = connectionManager;
        this.messageProcessor = messageProcessor;
        this.fileWriter = fileWriter;


        this.input = new DataInputStream(socket.getInputStream());
        this.output = new DataOutputStream(socket.getOutputStream());

        connectionManager.addClient(clientId, this);
    }

    @Override
    public void run() {

    }


    public void disconnect() {
        if (!running) {
            return;
        }
        running = false;

        try {
            socket.close();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }
}
