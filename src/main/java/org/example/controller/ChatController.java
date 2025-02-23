package org.example.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class ChatController {

  private final ChatClient chatClient;

  private final ChatModel chatModel;

  public ChatController(
      ChatClient.Builder chatClientBuilder,
      ChatModel chatModel,
      ChatMemory chatMemory,
      VectorStore vectorStore) {
    this.chatClient =
        chatClientBuilder
            .defaultAdvisors(
                new MessageChatMemoryAdvisor(chatMemory),
//                new QuestionAnswerAdvisor(
//                    vectorStore, SearchRequest.builder().topK(4).similarityThresholdAll().build()),
                new SimpleLoggerAdvisor())
            .build();
    this.chatModel = chatModel;
  }

  @RequestMapping(path = "/chat")
  public String chat(@RequestParam("message") String message) {
    return chatClient
        .prompt()
        //        .functions("getWeatherServiceFunction")
        .user(message)
        .call()
        .content();
  }

  @RequestMapping(path = "/stream/chat")
  public Flux<String> streamChat(
      HttpServletResponse response, @RequestParam("message") String message) {
    response.setCharacterEncoding("UTF-8");
    return chatClient.prompt().user(message).stream().content();
  }
}
