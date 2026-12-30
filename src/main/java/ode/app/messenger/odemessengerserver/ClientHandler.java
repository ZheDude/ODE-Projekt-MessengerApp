package ode.app.messenger.odemessengerserver;

import com.fasterxml.jackson.databind.ObjectMapper;
import ode.app.messenger.odemessengerapp.common.ChatMessage;
import ode.app.messenger.odemessengerapp.common.MessageType;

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
    private volatile long lastHeartbeat = System.nanoTime();


    public void updateLastHeartbeat(long timeNow) {
        this.lastHeartbeat = timeNow;
    }

    public long getLastHeartbeat() {
        return lastHeartbeat;
    }

    private final String sessionId = UUID.randomUUID().toString();
    private String userId;
    private String username;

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

        connectionManager.addSession(this);
    }

    @Override
    public void run() {
        /*Spaltet die Aufgabe des Lesens und Schreibens in 2 Threads auf.*/
        Thread writerThread = new Thread(
                this::writeMessages,
                "Writer-" + sessionId
        );

        writerThread.start();

        try {
            while (running) {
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
            System.out.println(e.getMessage());
            System.out.println("Client getrennt: " + sessionId);
        } finally {
            disconnect();

            try {
                writerThread.join(2000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void writeMessages() {
        try {
            while (running) {
                ChatMessage message = outgoingMessages.take();
                byte[] data = mapper.writeValueAsBytes(message);
                if (data.length > MAX_MESSAGE_SIZE) {
                    throw new IOException("Nachricht zu groß");
                }
                if (message.getType() != MessageType.PING && message.getType() != MessageType.LOGIN_SUCCESS) {
                    System.out.println("Message to write: " + message);

                }
                output.writeInt(data.length);
                output.write(data);
                output.flush();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            System.err.println("Fehler bei Client " + sessionId + ":");
            e.printStackTrace();
            this.disconnect();
        }
    }

    public void login(String userId, String username) {

        this.userId = userId;
        this.username = username;

        System.out.println(username + " logged in.");
    }

    public boolean sendMessage(ChatMessage message) {
        return running && outgoingMessages.offer(message);
    }


    public void disconnect() {
        if (!running) {
            return;
        }
        running = false;
        connectionManager.removeSession(this);
        try {
            socket.close();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }
    }

    @Override
    public String toString() {
        return this.getSessionId();
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}
