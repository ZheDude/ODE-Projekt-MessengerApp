package ode.app.messenger.odemessengerapp.common;

import java.util.Map;
import java.util.Set;

public class ConversationRepository {
    // Hardcoded to test
    private final Map<String, Set<String>> conversations = Map.of(
            "conversation-001", Set.of("userid-01", "userid-02", "userid-03"),
            "conversation-002", Set.of("userid-001", "userid-002")
    );

    public Set<String> getParticipants(String conversationId) {
        return conversations.get(conversationId);
    }
}
