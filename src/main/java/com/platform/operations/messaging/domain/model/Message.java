package com.platform.operations.messaging.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {
    
    @Id
    private String messageId;
    
    @Column(nullable = false)
    private String organizationId;
    
    private String conversationId;
    
    @Column(nullable = false)
    private String senderId;
    
    private String senderName;
    
    @Column(nullable = false)
    private String recipientId;
    
    private String recipientName;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageType messageType;
    
    private String subject;
    
    @Column(length = 8000, nullable = false)
    private String content;
    
    private String attachmentUrls; // Comma-separated URLs
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageStatus status;
    
    private LocalDateTime readAt;
    
    private Boolean isImportant;
    private Boolean isArchived;
    
    private String relatedEntityType; // APPLICATION, INTERVIEW, OFFER, etc.
    private String relatedEntityId;
    
    private LocalDateTime sentAt;
    private LocalDateTime createdAt;
}

