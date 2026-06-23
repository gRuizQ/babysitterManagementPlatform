package com.babysitter.platform.websocket;

import com.babysitter.platform.dto.message.MessageDtos;
import com.babysitter.platform.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class ChatWebSocketController {

    private final MessageService messageService;
    private final SimpMessagingTemplate messagingTemplate;

    @MessageMapping("/chat.send")
    public void send(MessageDtos.ChatMessage message) {
        MessageDtos.MessageResponse saved = messageService.send(
            message.senderId(),
            new MessageDtos.MessageRequest(message.receiverId(), message.message())
        );
        messagingTemplate.convertAndSend("/topic/conversations/" + saved.conversationId(), messageService.toChatMessage(saved));
    }
}
