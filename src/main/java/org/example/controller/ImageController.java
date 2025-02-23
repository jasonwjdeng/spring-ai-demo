package org.example.controller;

import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesis;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisParam;
import com.alibaba.dashscope.aigc.imagesynthesis.ImageSynthesisResult;
import com.alibaba.dashscope.exception.NoApiKeyException;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.URL;
import java.util.List;
import java.util.Map;
import org.springframework.ai.image.ImageModel;
import org.springframework.ai.image.ImagePrompt;
import org.springframework.ai.image.ImageResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ImageController {

  private final ImageModel imageModel;

  public ImageController(ImageModel imageModel) {
    this.imageModel = imageModel;
  }

  /** Use for models which are compatible with openai api. */
  @GetMapping("/image")
  public void image(HttpServletResponse response, @RequestParam("prompt") String prompt) {

    ImageResponse imageResponse = imageModel.call(new ImagePrompt(prompt));
    String imageUrl = imageResponse.getResult().getOutput().getUrl();

    try {
      URL url = URI.create(imageUrl).toURL();
      try (InputStream in = url.openStream()) {
        response.setHeader("Content-Type", MediaType.IMAGE_PNG_VALUE);
        response.getOutputStream().write(in.readAllBytes());
        response.getOutputStream().flush();
      }
    } catch (IOException e) {
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }

  /** Use for models which are compatible with dashscope api. */
  @RequestMapping("/image2")
  public void image2(HttpServletResponse response, @RequestParam("prompt") String prompt)
      throws NoApiKeyException {
    ImageSynthesis is = new ImageSynthesis();
    ImageSynthesisParam param =
        ImageSynthesisParam.builder()
            .model("flux-schnell")
            .size("1024*1024")
            .n(1)
            .prompt(prompt)
            .build();

    ImageSynthesisResult result = is.call(param);
    System.out.println(result);
    List<Map<String, String>> results = result.getOutput().getResults();
    Map<String, String> item = results.get(0);
    String imageUrl = item.get("url");
    try {
      URL url = URI.create(imageUrl).toURL();
      try (InputStream in = url.openStream()) {
        response.setHeader("Content-Type", MediaType.IMAGE_PNG_VALUE);
        response.getOutputStream().write(in.readAllBytes());
        response.getOutputStream().flush();
      }
    } catch (IOException e) {
      response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
    }
  }
}
