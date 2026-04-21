package com.example.springai.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestMapping;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/ai")
public class ChatController {
    private final ChatClient chatClient;
    private final ChatClient stoneChatClient;

    public ChatController(
            @Qualifier("chatClient") ChatClient chatClient,
            @Qualifier("stoneChatClient") ChatClient stoneChatClient) {
        this.chatClient = chatClient;
        this.stoneChatClient = stoneChatClient;
    }

    @GetMapping(value = "/chatflux", produces = "text/plain;charset=UTF-8")
    public Flux<String> chatflux(@RequestParam String prompt) {//流式输出
        return chatClient.prompt().user(prompt).stream().content();
    }

    @GetMapping(value = "/chat")
    public String chat(@RequestParam String prompt, @RequestParam String chatId) {//阻塞输出
        return chatClient
                .prompt()
                .user(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .content();
    }

    @GetMapping(value = "/stone_chat")
    public String stoneChat(@RequestParam String prompt) {//阻塞输出
        return stoneChatClient
                .prompt()
                .user(prompt)
                .call()
                .content();
    }
}
