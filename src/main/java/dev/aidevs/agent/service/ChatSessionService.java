package dev.aidevs.agent.service;

import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ChatSessionService {
    private final ChatMemory chatMemory;
    private final Map<String, Integer> iterationCounts = new ConcurrentHashMap<>();

    public ChatSessionService() {
        this.chatMemory = new InMemoryChatMemory();
    }

    public int incrementIterations(String sessionId) {
        return iterationCounts.merge(sessionId, 1, Integer::sum);
    }

    public int getIterations(String sessionId) {
        return iterationCounts.getOrDefault(sessionId, 0);
    }

    public void resetIterations(String sessionId) {
        iterationCounts.remove(sessionId);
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
