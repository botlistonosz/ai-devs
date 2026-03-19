package dev.aidevs.agent.service;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatSessionService {
    private final ChatMemory chatMemory;

    public ChatSessionService() {
        this.chatMemory = new InMemoryChatMemory();
    }

    public void addMessage(String sessionId, Message message) {
        chatMemory.add(sessionId, message);
    }

    public void addMessages(String sessionId, List<Message> messages) {
        messages.forEach(msg -> chatMemory.add(sessionId, msg));
    }

    public List<Message> getMessages(String sessionId) {
        return chatMemory.get(sessionId, 100);
    }
    
    public void clear(String sessionId) {
        chatMemory.clear(sessionId);
    }
}
