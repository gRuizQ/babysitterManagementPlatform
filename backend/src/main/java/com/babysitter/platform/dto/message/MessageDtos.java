package com.babysitter.platform.dto.message;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

public final class MessageDtos {

    private MessageDtos() {
    }

    public record MessageRequest(
        @NotBlank String receiverId,
        @NotBlank String message
    ) {
    }

    public record MessageResponse(
        String id,
        String conversationId,
        String senderId,
        String receiverId,
        String message,
        Instant timestamp,
        boolean read
    ) {
    }

    public record ChatMessage(
        String conversationId,
        String senderId,
        String receiverId,
        String message,
        Instant timestamp
    ) {
    }
}
