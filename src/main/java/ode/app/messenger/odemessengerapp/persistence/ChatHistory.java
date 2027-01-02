package ode.app.messenger.odemessengerapp.persistence;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ode.app.messenger.odemessengerapp.common.ChatMessage;

public class ChatHistory {
    private final Path storagePath;
    private final ObjectMapper mapper;

    public ChatHistory(Path storagePath) {
        this.storagePath = storagePath;
        mapper = new ObjectMapper();
    }

    public void saveMessage(ChatMessage message) {
        try (BufferedWriter bufferedWriter = new BufferedWriter(new FileWriter(storagePath.toString(), true))) {
            String to_json = mapper.writeValueAsString(message);
            bufferedWriter.write(to_json);
            bufferedWriter.newLine();
        } catch (JsonProcessingException e) {
            System.err.println("Message Text could not be converted to JSON!" + e.getMessage());
        } catch (FileNotFoundException e) {
            System.err.println("StoragePath could not be found!" + e.getMessage());
        } catch (IOException e) {
            System.err.println("Message could not be saved: " + e.getMessage());
        }
    }

    public List<ChatMessage> loadMessages() {
        ArrayList<ChatMessage> messages = new ArrayList<>();

        if (Files.notExists(storagePath)) {
            return messages;
        }

        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(storagePath.toString()))) {
            String line;
            while ((line = bufferedReader.readLine()) != null) {
                messages.add(mapper.readValue(line, ChatMessage.class));
            }
        } catch (JsonProcessingException e) {
            System.err.println("JSON could not be converted to ChatMessage: " + e.getMessage());
        } catch (FileNotFoundException e) {
            System.err.println("StoragePath could not be found!" + e.getMessage());
        } catch (IOException e) {
            System.err.println("Message could not be loaded: " + e.getMessage());
        }

        return messages;
    }
}

