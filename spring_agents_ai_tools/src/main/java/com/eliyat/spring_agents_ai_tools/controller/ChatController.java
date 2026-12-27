package com.eliyat.spring_agents_ai_tools.controller;

import com.eliyat.spring_agents_ai_tools.service.ChatService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins="*")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService){
        this.chatService=chatService;
    }

    @PostMapping("/chat")
    public String chat(@RequestBody String message){
        return chatService.chat(message);
    }
}
