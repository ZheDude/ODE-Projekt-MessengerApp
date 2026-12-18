package ode.app.messenger.odemessengerserver;

import com.fasterxml.jackson.databind.ObjectMapper;
import ode.app.messenger.odemessengerapp.common.ChatMessage;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * @author mehmet
 * This Class gets used to create a Thread/Service per connected Client.
 *
 */
public class ClientHandler implements Runnable {
    private static final int MAX_MESSAGE_SIZE = 64 * 1024;

    private final Socket socket;
    private final ConnectionManager connectionManager;
    private final MessageProcessor messageProcessor;
    private final FileWriterService fileWriter;
    private final DataInputStream input;
    private final DataOutputStream output;

    private final ObjectMapper mapper = new ObjectMapper();


    private final BlockingQueue<ChatMessage> outgoingMessages = new LinkedBlockingQueue<>(500);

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
        Thread writerThread = new Thread(
                this::writeMessages,
                "Writer-" + clientId
        );

        writerThread.start();

        try {
            while (running ) {
                int length = input.readInt();
                if (length <= 0 || length > MAX_MESSAGE_SIZE) {
                    throw new IOException("Ungültige Nachrichtenlänge");
                }
                byte[] data = new byte[length];
                input.readFully(data);
                ChatMessage message =
                        mapper.readValue(data, ChatMessage.class);
                messageProcessor.process(message, this);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private void writeMessages(){
        try {
            while(running) {
                ChatMessage message = outgoingMessages.take();
                byte[] data = mapper.writeValueAsBytes(message);
                if (data.length > MAX_MESSAGE_SIZE) {
                    throw new IOException("Nachricht zu groß");
                }
                output.writeInt(data.length);
                output.write(data);
                output.flush();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            this.disconnect();
        }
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
