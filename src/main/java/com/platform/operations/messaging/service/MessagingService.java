package com.platform.operations.messaging.service;

import com.platform.operations.messaging.domain.model.*;
import com.platform.operations.messaging.repository.ConversationRepository;
import com.platform.operations.messaging.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MessagingService {

    private final MessageRepository messageRepository;
    private final ConversationRepository conversationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Transactional
    public Message sendMessage(Message message, String senderId) {
        log.info("Sending message from {} to {}", senderId, message.getRecipientId());

        message.setMessageId(UUID.randomUUID().toString());
        message.setSenderId(senderId);
        message.setStatus(MessageStatus.SENT);
        message.setSentAt(LocalDateTime.now());
        message.setCreatedAt(LocalDateTime.now());

        // Create or update conversation
        String conversationId = getOrCreateConversation(
            message.getOrganizationId(),
            senderId,
            message.getRecipientId(),
            message.getMessageType()
        );
        message.setConversationId(conversationId);

        Message saved = messageRepository.save(message);

        // Update conversation
        updateConversation(conversationId, saved);

        // Publish event for real-time delivery
        kafkaTemplate.send("operations.message.sent", Map.of(
            "messageId", saved.getMessageId(),
            "senderId", senderId,
            "recipientId", saved.getRecipientId(),
            "preview", truncate(saved.getContent(), 100)
        ));

        return saved;
    }

    @Transactional
    public Message markAsRead(String messageId, String userId) {
        Message message = messageRepository.findById(messageId)
            .orElseThrow(() -> new RuntimeException("Message not found"));

        if (!message.getRecipientId().equals(userId)) {
            throw new RuntimeException("Not authorized to mark this message as read");
        }

        message.setStatus(MessageStatus.READ);
        message.setReadAt(LocalDateTime.now());

        return messageRepository.save(message);
    }

    @Transactional
    public void markConversationAsRead(String conversationId, String userId) {
        List<Message> unread = messageRepository.findByConversationIdOrderBySentAtDesc(conversationId);
        
        for (Message message : unread) {
            if (message.getRecipientId().equals(userId) && message.getStatus() != MessageStatus.READ) {
                message.setStatus(MessageStatus.READ);
                message.setReadAt(LocalDateTime.now());
                messageRepository.save(message);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<Message> getConversationMessages(String conversationId) {
        return messageRepository.findByConversationIdOrderBySentAtDesc(conversationId);
    }

    @Transactional(readOnly = true)
    public List<Conversation> getMyConversations(String userId) {
        return conversationRepository.findByParticipant(userId);
    }

    @Transactional(readOnly = true)
    public List<Message> getUnreadMessages(String userId) {
        return messageRepository.findUnreadByRecipient(userId);
    }

    @Transactional(readOnly = true)
    public Long countUnreadMessages(String userId) {
        return messageRepository.countUnreadByRecipient(userId);
    }

    private String getOrCreateConversation(String organizationId, String user1, String user2, MessageType type) {
        ConversationType convType = (type == MessageType.CANDIDATE_MESSAGE) 
            ? ConversationType.CANDIDATE 
            : ConversationType.DIRECT;

        return conversationRepository.findDirectConversation(user1, user2)
            .map(Conversation::getConversationId)
            .orElseGet(() -> {
                Conversation conv = Conversation.builder()
                    .conversationId(UUID.randomUUID().toString())
                    .organizationId(organizationId)
                    .participantIds(user1 + "," + user2)
                    .type(convType)
                    .unreadCount(0)
                    .createdAt(LocalDateTime.now())
                    .build();
                return conversationRepository.save(conv).getConversationId();
            });
    }

    private void updateConversation(String conversationId, Message message) {
        conversationRepository.findById(conversationId).ifPresent(conv -> {
            conv.setLastMessageId(message.getMessageId());
            conv.setLastMessagePreview(truncate(message.getContent(), 50));
            conv.setLastMessageAt(message.getSentAt());
            conv.setUnreadCount(conv.getUnreadCount() + 1);
            conv.setUpdatedAt(LocalDateTime.now());
            conversationRepository.save(conv);
        });
    }

    private String truncate(String text, int length) {
        if (text == null) return "";
        return text.length() <= length ? text : text.substring(0, length) + "...";
    }
}

