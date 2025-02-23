package org.example.service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class VectorStoreService {

  private final ResourcePatternResolver resourcePatternResolver;

  private final VectorStore vectorStore;

  public VectorStoreService(
      ResourcePatternResolver resourcePatternResolver, VectorStore vectorStore) {

    this.resourcePatternResolver = resourcePatternResolver;
    this.vectorStore = vectorStore;
  }

  public void ingestToVectorStore(String path) {
    try {
      // Get all resource files in the directory
      Resource[] resources = resourcePatternResolver.getResources(path);
      for (Resource fileResource : resources) {
        if (fileResource.isReadable()) {
          // Read file content and write to vectorStore
          vectorStore.write(new TokenTextSplitter().transform(new TextReader(fileResource).read()));
        }
      }
      test();
    } catch (IOException e) {
      log.error("Error reading resources from directory", e);
    }
  }

  private void test() {
    Optional.ofNullable(vectorStore.similaritySearch("水哥用哪个版本的Ollama"))
        //            .orElseThrow(() -> new RuntimeException("No similar document found"))
        .orElse(List.of())
        .forEach(
            doc -> {
              log.debug("Found similar document:{}", doc.getText());
            });
  }
}
