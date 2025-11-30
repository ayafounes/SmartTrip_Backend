package com.smarttrip.repository;



import com.smarttrip.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {
    List<ChatMessage> findByUserIdOrderByCreatedAtAsc(Long userId);
    List<ChatMessage> findTop10ByUserIdOrderByCreatedAtDesc(Long userId);
    void deleteByUserId(Long userId);
    long countByUserId(Long userId);
}
