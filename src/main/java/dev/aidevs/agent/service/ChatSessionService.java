package dev.aidevs.agent.service;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatSessionService {
    private final ChatMemory chatMemory;
    private static final String CONVERSATION_ID = "default-session";

    public ChatSessionService() {
        this.chatMemory = new InMemoryChatMemory();
    }

    public void addMessage(Message message) {
        chatMemory.add(CONVERSATION_ID, message);
    }

    public void addMessages(List<Message> messages) {
        messages.forEach(msg -> chatMemory.add(CONVERSATION_ID, msg));
    }

    public List<Message> getMessages() {
        return chatMemory.get(CONVERSATION_ID, 100);
    }
    
    public void clear() {
        chatMemory.clear(CONVERSATION_ID);
    }
}
