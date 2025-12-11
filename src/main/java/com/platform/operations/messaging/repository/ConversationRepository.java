package com.platform.operations.messaging.repository;

import com.platform.operations.messaging.domain.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, String> {
    
    @Query("SELECT c FROM Conversation c WHERE c.participantIds LIKE %:userId% ORDER BY c.lastMessageAt DESC")
    List<Conversation> findByParticipant(String userId);
    
    @Query("SELECT c FROM Conversation c WHERE c.type = 'DIRECT' AND " +
           "c.participantIds LIKE %:userId1% AND c.participantIds LIKE %:userId2%")
    Optional<Conversation> findDirectConversation(String userId1, String userId2);
}

