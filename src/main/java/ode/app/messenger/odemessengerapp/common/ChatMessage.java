package ode.app.messenger.odemessengerapp.common;

public class ChatMessage {
    private MessageType type;
    private String senderId;
    private String content;
    private long timestamp;

    public ChatMessage(MessageType type, String senderId, String content, long timestamp) {
        this.type = type;
        this.senderId = senderId;
        this.content = content;
        this.timestamp = timestamp;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return "ChatMessage{" +
                "type=" + type +
                ", senderId='" + senderId + '\'' +
                ", content='" + content + '\'' +
                ", timestamp=" + timestamp +
                '}';
    }
}
