package com.babysitter.platform.service;

import com.babysitter.platform.dto.message.MessageDtos;
import com.babysitter.platform.model.Message;
import com.babysitter.platform.repository.MessageRepository;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MessageService {

    private final MessageRepository messageRepository;

    public MessageDtos.MessageResponse send(String senderId, MessageDtos.MessageRequest request) {
        String conversationId = buildConversationId(senderId, request.receiverId());
        Message saved = messageRepository.save(Message.builder()
            .conversationId(conversationId)
            .senderId(senderId)
            .receiverId(request.receiverId())
            .message(request.message())
            .timestamp(Instant.now())
            .read(false)
            .build());
        return map(saved);
    }

    public List<MessageDtos.MessageResponse> findConversation(String conversationId) {
        return messageRepository.findByConversationIdOrderByTimestampAsc(conversationId).stream().map(this::map).toList();
    }

    public MessageDtos.ChatMessage toChatMessage(MessageDtos.MessageResponse message) {
        return new MessageDtos.ChatMessage(
            message.conversationId(),
            message.senderId(),
            message.receiverId(),
            message.message(),
            message.timestamp()
        );
    }

    public String buildConversationId(String senderId, String receiverId) {
        return senderId.compareTo(receiverId) <= 0 ? senderId + "_" + receiverId : receiverId + "_" + senderId;
    }

    private MessageDtos.MessageResponse map(Message message) {
        return new MessageDtos.MessageResponse(
            message.getId(),
            message.getConversationId(),
            message.getSenderId(),
            message.getReceiverId(),
            message.getMessage(),
            message.getTimestamp(),
            message.isRead()
        );
    }
}
