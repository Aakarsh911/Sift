package dev.sift.api.controller;

import dev.sift.api.service.ChatService;
import dev.sift.common.dto.ChatRequest;
import dev.sift.common.dto.ChatResponse;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse ask(@RequestBody ChatRequest request) {
        return chatService.ask(request.question());
    }
}
