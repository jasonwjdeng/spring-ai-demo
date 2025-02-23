package org.example;

import lombok.extern.slf4j.Slf4j;
import org.example.service.VectorStoreService;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@Slf4j
@SpringBootApplication
public class App {
  public static void main(String[] args) {
    SpringApplication.run(App.class, args);
  }

  @Bean
  CommandLineRunner initVectorStore(VectorStoreService vectorStoreService) {
    return args -> {
      //      vectorStoreService.ingestToVectorStore("classpath*:rag/**/*.{txt,md}");
    };
  }

  @Bean
  ChatMemory chatMemory() {
    return new InMemoryChatMemory();
  }

  @Bean
  VectorStore vectorStore(EmbeddingModel embeddingModel) {
    return SimpleVectorStore.builder(embeddingModel).build();
  }
}
