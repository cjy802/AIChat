package com.example.springai.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

//编写注册类，将自定义的ai的模型注册进spring容器中
@Configuration
public class CommonConfiguration {
        @Bean("chatClient")
        public ChatClient chatClient(ChatModel model, ChatMemory chatMemory) {
                return ChatClient
                                .builder(model)
                                .defaultSystem("你叫蓝蓝，是一个专业的代码助手")// 系统提示词
                                .defaultAdvisors(
                                                new SimpleLoggerAdvisor(),
                                                MessageChatMemoryAdvisor.builder(chatMemory).build())// 环绕增强，输出日志，需要配置为debug级别
                                .build();
        }

        @Bean
        public ChatClient stoneChatClient(ChatModel model, ChatMemory chatMemory) {

                return ChatClient.builder(model)
                                .defaultSystem("只返回0、1或2中的一个数字")
                                .defaultAdvisors(
                                                new SimpleLoggerAdvisor(),
                                                MessageChatMemoryAdvisor.builder(chatMemory).build())
                                .build();
        }

        @Bean
        public ChatMemory chatMemory() {
                return MessageWindowChatMemory.builder()
                                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                                .build();
        }
}
