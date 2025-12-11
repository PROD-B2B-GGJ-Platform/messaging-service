package com.platform.operations.messaging.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "conversations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Conversation {
    
    @Id
    private String conversationId;
    
    @Column(nullable = false)
    private String organizationId;
    
    private String title;
    
    @Column(nullable = false)
    private String participantIds; // Comma-separated user IDs
    
    @Enumerated(EnumType.STRING)
    private ConversationType type;
    
    private String lastMessageId;
    private String lastMessagePreview;
    private LocalDateTime lastMessageAt;
    
    private Integer unreadCount;
    
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}

