package com.smarttrip.controller;




import com.smarttrip.agent.SmartTripAgent;
import com.smarttrip.dto.ChatRequest;
import com.smarttrip.dto.ChatResponse;
import com.smarttrip.model.ChatMessage;
import com.smarttrip.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:8900")
public class ChatController {

    private final SmartTripAgent agent;
    private final ChatService chatService;

    @PostMapping("/message")
    public ResponseEntity<ChatResponse> sendMessage(@Valid @RequestBody ChatRequest request) {
        log.info("💬 Received chat message from user {}: {}", request.getUserId(), request.getMessage());

        try {
            // Save user message
            chatService.saveMessage(request.getUserId(), "user", request.getMessage());

            // Get AI response
            ChatResponse response = agent.chat(request.getMessage());

            // Save assistant response
            chatService.saveMessage(request.getUserId(), "assistant", response.getMessage());

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("❌ Error processing chat message", e);
            return ResponseEntity.ok(ChatResponse.builder()
                    .message("I apologize, but I'm having trouble processing your request. Please try again.")
                    .type("error")
                    .build());
        }
    }

    @GetMapping("/history/{userId}")
    public ResponseEntity<List<ChatMessage>> getChatHistory(@PathVariable Long userId) {
        log.info("📜 Fetching chat history for user: {}", userId);
        List<ChatMessage> history = chatService.getChatHistory(userId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/recent/{userId}")
    public ResponseEntity<List<ChatMessage>> getRecentMessages(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        log.info("📜 Fetching recent {} messages for user: {}", limit, userId);
        List<ChatMessage> messages = chatService.getRecentMessages(userId, limit);
        return ResponseEntity.ok(messages);
    }

    @DeleteMapping("/history/{userId}")
    public ResponseEntity<Void> clearChatHistory(@PathVariable Long userId) {
        log.info("🗑️ Clearing chat history for user: {}", userId);
        chatService.clearHistory(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/history/{userId}/count")
    public ResponseEntity<Long> countMessages(@PathVariable Long userId) {
        long count = chatService.countMessagesByUser(userId);
        return ResponseEntity.ok(count);
    }
}