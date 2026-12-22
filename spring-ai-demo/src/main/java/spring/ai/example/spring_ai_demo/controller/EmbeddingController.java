package spring.ai.example.spring_ai_demo.controller;

import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;

@RestController
public class EmbeddingController {

    private final EmbeddingModel embeddingModel;

    @Autowired
    public EmbeddingController(EmbeddingModel embeddingModel) {
        this.embeddingModel = embeddingModel;
    }

    @GetMapping("/embeddings")
    public List<float[]> getEmbeddingAsJsonArray(@RequestParam(value = "text", defaultValue = "Hello World") String text) {
        return Collections.singletonList(embeddingModel.embed(text));
    }
}
