package com.platform.operations.messaging.api;

import com.platform.operations.messaging.domain.model.Conversation;
import com.platform.operations.messaging.domain.model.Message;
import com.platform.operations.messaging.service.MessagingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessagingController {

    private final MessagingService messagingService;

    @PostMapping
    public ResponseEntity<Message> sendMessage(
        @RequestHeader("X-Organization-Id") String organizationId,
        @RequestHeader("X-User-Id") String userId,
        @RequestBody Message message
    ) {
        message.setOrganizationId(organizationId);
        return ResponseEntity.ok(messagingService.sendMessage(message, userId));
    }

    @GetMapping("/conversations")
    public ResponseEntity<List<Conversation>> getMyConversations(
        @RequestHeader("X-User-Id") String userId
    ) {
        return ResponseEntity.ok(messagingService.getMyConversations(userId));
    }

    @GetMapping("/conversations/{conversationId}")
    public ResponseEntity<List<Message>> getConversationMessages(
        @PathVariable String conversationId
    ) {
        return ResponseEntity.ok(messagingService.getConversationMessages(conversationId));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<Message>> getUnreadMessages(
        @RequestHeader("X-User-Id") String userId
    ) {
        return ResponseEntity.ok(messagingService.getUnreadMessages(userId));
    }

    @GetMapping("/unread/count")
    public ResponseEntity<Map<String, Long>> countUnread(
        @RequestHeader("X-User-Id") String userId
    ) {
        return ResponseEntity.ok(Map.of("count", messagingService.countUnreadMessages(userId)));
    }

    @PostMapping("/{messageId}/read")
    public ResponseEntity<Message> markAsRead(
        @RequestHeader("X-User-Id") String userId,
        @PathVariable String messageId
    ) {
        return ResponseEntity.ok(messagingService.markAsRead(messageId, userId));
    }

    @PostMapping("/conversations/{conversationId}/read")
    public ResponseEntity<Void> markConversationAsRead(
        @RequestHeader("X-User-Id") String userId,
        @PathVariable String conversationId
    ) {
        messagingService.markConversationAsRead(conversationId, userId);
        return ResponseEntity.ok().build();
    }
}

