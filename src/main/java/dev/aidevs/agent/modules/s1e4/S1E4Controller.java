package dev.aidevs.agent.modules.s1e4;

import dev.aidevs.agent.model.ChatResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/s1e4")
public class S1E4Controller {

    private final S1E4AgentService s1e4AgentService;

    public S1E4Controller(S1E4AgentService s1e4AgentService) {
        this.s1e4AgentService = s1e4AgentService;
    }

    @PostMapping("/chat")
    public ResponseEntity<ChatResponseDTO> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        ChatResponseDTO response = s1e4AgentService.processDeclaration(message);
        return ResponseEntity.ok(response);
    }
}
