package com.platform.operations.messaging.repository;

import com.platform.operations.messaging.domain.model.Message;
import com.platform.operations.messaging.domain.model.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, String> {
    
    List<Message> findByConversationIdOrderBySentAtDesc(String conversationId);
    
    List<Message> findByRecipientIdAndStatusOrderBySentAtDesc(String recipientId, MessageStatus status);
    
    @Query("SELECT m FROM Message m WHERE m.recipientId = :userId AND m.status != 'READ' ORDER BY m.sentAt DESC")
    List<Message> findUnreadByRecipient(String userId);
    
    @Query("SELECT COUNT(m) FROM Message m WHERE m.recipientId = :userId AND m.status != 'READ'")
    Long countUnreadByRecipient(String userId);
    
    List<Message> findByRelatedEntityTypeAndRelatedEntityId(String entityType, String entityId);
}

