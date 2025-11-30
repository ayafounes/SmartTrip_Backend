package com.smarttrip.service;



import com.smarttrip.model.ChatMessage;
import com.smarttrip.model.User;
import com.smarttrip.repository.ChatMessageRepository;
import com.smarttrip.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @Transactional
    public ChatMessage saveMessage(Long userId, String role, String content) {
        log.info("💬 Saving {} message for user {}", role, userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        ChatMessage message = new ChatMessage();
        message.setUser(user);
        message.setRole(role);
        message.setContent(content);

        return chatMessageRepository.save(message);
    }

    public List<ChatMessage> getChatHistory(Long userId) {
        log.info("📜 Fetching chat history for user {}", userId);
        return chatMessageRepository.findByUserIdOrderByCreatedAtAsc(userId);
    }

    public List<ChatMessage> getRecentMessages(Long userId, int limit) {
        return chatMessageRepository.findTop10ByUserIdOrderByCreatedAtDesc(userId);
    }

    @Transactional
    public void clearHistory(Long userId) {
        log.info("🗑️ Clearing chat history for user {}", userId);
        chatMessageRepository.deleteByUserId(userId);
    }

    public long countMessagesByUser(Long userId) {
        return chatMessageRepository.countByUserId(userId);
    }
}