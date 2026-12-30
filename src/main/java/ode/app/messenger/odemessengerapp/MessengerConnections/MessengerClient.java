package ode.app.messenger.odemessengerapp.MessengerConnections;

import com.fasterxml.jackson.databind.ObjectMapper;
import ode.app.messenger.odemessengerapp.common.ChatMessage;
import ode.app.messenger.odemessengerapp.common.MessageType;
import ode.app.messenger.odemessengerapp.common.User;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

public class MessengerClient {
    private static final int MAX_MESSAGE_SIZE = 64 * 1024;

    private final String userId;
    private final String username;
    private final String host;
    private final int port;

    private final ObjectMapper mapper = new ObjectMapper();

    private final BlockingQueue<ChatMessage> outgoingMessages =
            new LinkedBlockingQueue<>();

    private final AtomicBoolean stopping = new AtomicBoolean(false);
    private volatile boolean loggedIn = false;

    private Socket socket;
    private DataInputStream input;
    private DataOutputStream output;

    private Thread readerThread;
    private Thread writerThread;

    private volatile MessageListener messageListener;

    private static final ChatMessage STOP_MESSAGE =
            new ChatMessage(
                    MessageType.STOP,
                    null,
                    null,
                    null, null, null
            );

    public MessengerClient(User user, String host, int port) {
        this.userId = user.getUserId();
        this.username = user.getUsername();
        this.host = host;
        this.port = port;
    }

    public void setMessageListener(MessageListener messageListener) {
        this.messageListener = messageListener;
    }

    public void connect() {

        try {
            socket = new Socket(host, port);

            input = new DataInputStream(socket.getInputStream());
            output = new DataOutputStream(socket.getOutputStream());
            startThreads();
            sendLogin();
        } catch (IOException e) {
            System.err.println(
                    username + " could not connect: " + e.getMessage()
            );
        }
    }

    private void sendLogin() {
        ChatMessage login = new ChatMessage(
                MessageType.LOGIN,
                null,
                null,
                userId,
                "SERVER",
                username
        );
        outgoingMessages.offer(login);
    }

    private void startThreads() {

        readerThread = new Thread(
                this::readMessages,
                username + "-Reader"
        );

        writerThread = new Thread(
                this::writeMessages,
                username + "-Writer"
        );

        writerThread.start();
        readerThread.start();
    }

    // --------------------------------------------------
    // READING
    // --------------------------------------------------

    private void readMessages() {

        try {
            while (!stopping.get()) {

                int length = input.readInt();

                if (length <= 0 || length > MAX_MESSAGE_SIZE) {
                    throw new IOException("Invalid message length");
                }

                byte[] data = new byte[length];
                input.readFully(data);

                ChatMessage message =
                        mapper.readValue(data, ChatMessage.class);

                processMessage(message);
            }

        } catch (IOException e) {

            if (!stopping.get()) {
                System.out.println(
                        username + " lost connection: " + e.getMessage()
                );
            }

        } finally {
            stopFromServer();
        }
    }

    private void processMessage(ChatMessage message) {

        if (message == null || message.getType() == null) {
            return;
        }

        switch (message.getType()) {
            case LOGIN_SUCCESS:
                loggedIn = true;
                System.out.println(username + " logged in successfully!");
                break;

            case PING:
                sendPong();
                break;

            case CHAT_MESSAGE:
                System.out.println(
                        "[" + username + "] Message from "
                                + message.getSenderId()
                                + ": " + message.getContent()
                );
                if(messageListener != null){
                    messageListener.onMessageReceived(message);
                }
                break;

            case DISCONNECT:
                System.out.println(username + ": Server disconnected us");
                break;

            case ERROR:
                System.err.println(
                        username + " server error: " + message.getContent()
                );
                break;

            default:
                System.out.println(
                        username + " received: " + message.getType()
                );
        }
    }

    // --------------------------------------------------
    // WRITING
    // --------------------------------------------------

    private void writeMessages() {

        try {
            while (true) {

                ChatMessage message = outgoingMessages.take();

                if (message.getType() == MessageType.STOP) {
                    break;
                }

                byte[] data = mapper.writeValueAsBytes(message);

                if (data.length > MAX_MESSAGE_SIZE) {
                    System.err.println("Message too large!");
                    continue;
                }

                output.writeInt(data.length);
                output.write(data);
                output.flush();
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();

        } catch (IOException e) {

            if (!stopping.get()) {
                System.err.println(
                        username + " writing failed: " + e.getMessage()
                );
            }

        } finally {
            stopFromServer();
        }
    }

    // --------------------------------------------------
    // SENDING MESSAGES
    // --------------------------------------------------

    public ChatMessage sendMessage(String conversationId, String content) {
        if (!loggedIn) {
            System.out.println("You are not logged in yet.");
            return null;
        }

        if (stopping.get()) {
            System.err.println(username + " is not connected.");
            return null;
        }

        ChatMessage message = new ChatMessage(
                MessageType.CHAT_MESSAGE,
                UUID.randomUUID().toString(),
                conversationId,
                this.userId,
                null,
                content
        );
        outgoingMessages.offer(message);

        return message;
    }

    private void sendPong() {

        ChatMessage pong = new ChatMessage(
                MessageType.PONG,
                null,
                null,
                null,
                null,
                "pong"
        );

        outgoingMessages.offer(pong);
    }

    // --------------------------------------------------
    // DISCONNECT
    // --------------------------------------------------

    public void disconnect() {

        if (!stopping.compareAndSet(false, true)) {
            return;
        }

        System.out.println(username + " disconnecting...");

        // DISCONNECT is sent before STOP because the queue is FIFO.
        outgoingMessages.offer(
                new ChatMessage(
                        MessageType.DISCONNECT,
                        null,
                        null, null, null, null
                )
        );

        outgoingMessages.offer(STOP_MESSAGE);

        try {
            if (writerThread != null) {
                writerThread.join(2000);
            }

            closeSocket();

            if (readerThread != null) {
                readerThread.join(1000);
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            closeSocket();
        }
    }

    private void stopFromServer() {

        stopping.set(true);
        closeSocket();

        if (writerThread != null && writerThread != Thread.currentThread()) {
            writerThread.interrupt();
        }
    }

    private void closeSocket() {

        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing socket: " + e.getMessage());
        }
    }

    public String getUsername() {
        return username;
    }

    public static void main(String[] args) throws InterruptedException {
        User userA = new User("userid-01", "Max");
        MessengerClient clientA = new MessengerClient(userA, "localhost", 8081);

        User userB = new User("userid-02", "Lisa");
        MessengerClient clientB = new MessengerClient(userB, "localhost", 8081);

        User userC = new User("userid-03", "Tom");
        MessengerClient clientC = new MessengerClient(userC, "localhost", 8081);

        // Connect all clients
        clientA.connect();
        clientB.connect();
        clientC.connect();

        Thread.sleep(1000);

        // Send some test messages
        clientA.sendMessage("conversation-001", "Hello everyone!");
        Thread.sleep(500);
        clientB.sendMessage("conversation-001", "Hey Max!");

        Thread.sleep(1000);

        clientC.sendMessage("conversation-001", "What's up?");

        // Keep the main thread alive for testing
        Thread.sleep(10000);

        // Disconnect clients
        clientA.disconnect();
        clientB.disconnect();
        clientC.disconnect();
    }
}
