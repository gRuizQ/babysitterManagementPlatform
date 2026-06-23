package com.babysitter.platform.controller;

import com.babysitter.platform.dto.message.MessageDtos;
import com.babysitter.platform.security.JwtUserPrincipal;
import com.babysitter.platform.service.MessageService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final MessageService messageService;

    @PostMapping
    public MessageDtos.MessageResponse send(@Valid @RequestBody MessageDtos.MessageRequest request, @AuthenticationPrincipal JwtUserPrincipal principal) {
        return messageService.send(principal.getUserId(), request);
    }

    @GetMapping("/{conversationId}")
    public List<MessageDtos.MessageResponse> conversation(@PathVariable String conversationId) {
        return messageService.findConversation(conversationId);
    }
}
