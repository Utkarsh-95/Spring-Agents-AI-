package spring.ai.example.spring_ai_demo.service;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.io.File;
import java.util.List;

@Service
public class RagService {

    private static final Logger log = LoggerFactory.getLogger(RagService.class);

    private final SimpleVectorStore vectorStore;
    private final ChatClient chatClient;

    @Value("classpath:/docs/ITsecurity.pdf")
    private Resource policyFile;

    @Value("${app.vectorstore.path}")
    private String vectorStorePath;

    public RagService(SimpleVectorStore vectorStore, ChatClient.Builder builder) {
        this.vectorStore = vectorStore;
        this.chatClient = builder
                .defaultAdvisors(QuestionAnswerAdvisor.builder(vectorStore).build())
                .build();
    }

    // 1. Ingestion: Load the document into SimpleVectorStore
//    @PostConstruct
    public void init() {
        File storeFile = new File(vectorStorePath);

        if (storeFile.exists() && storeFile.length() > 0) {
            vectorStore.load(storeFile);
            log.info("Loaded existing vector store from {}", vectorStorePath);
            return;
        }

        // a. Read the file from resources (Note: 2.x defaults to a 10M char limit)
        TikaDocumentReader tikaDocumentReader = new TikaDocumentReader(policyFile);
        List<Document> docs = tikaDocumentReader.read();
        log.info("Extracted document size: {}", docs.size());

        // b. Split text into chunks
        TextSplitter textSplitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .withMaxNumChunks(400)
                .build();

        // c. Generate embeddings & add to store
        vectorStore.add(textSplitter.split(docs));
        log.info("Successfully added document chunks to the vector store.");

        // d. Persist locally to JSON file
        if (storeFile.getParentFile() != null) {
            storeFile.getParentFile().mkdirs();
        }
        vectorStore.save(storeFile);
        log.info("Knowledge base successfully saved to {}", vectorStorePath);
    }

    // 2. Retrieval: Ask questions based on the stored data
    public String askQuestion(String message) {
        return chatClient
                .prompt()
                .user(message)
                .call()
                .content();
    }

    public List<String> semanticSearch(String query) {
        return vectorStore
                .similaritySearch(SearchRequest.builder()
                        .query(query)
                        .similarityThreshold(0.2)
                        .topK(3)
                        .build())
                .stream()
                .map(Document::getText)
                .toList();
    }
}
