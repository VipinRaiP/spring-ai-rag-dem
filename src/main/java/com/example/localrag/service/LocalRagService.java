package com.example.localrag.service;

import com.example.localrag.registry.DocChunkRegistry;
import com.example.localrag.registry.DocChunkRegistryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LocalRagService {
    private final VectorStore vectorStore;
    private final DocChunkRegistryRepository registryRepository;
    private final ChatClient chatClient;

    public LocalRagService(VectorStore vectorStore, 
                           DocChunkRegistryRepository registryRepository, 
                           ChatClient.Builder chatClientBuilder) {
        this.vectorStore = vectorStore;
        this.registryRepository = registryRepository;
        // Attaches vector search retrieval automatically ahead of context generation
        this.chatClient = chatClientBuilder
                .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore, SearchRequest.defaults()))
                .build();
    }

    @Transactional
    public String ingestDocument(String docId, Resource fileResource) throws NoSuchAlgorithmException, IOException {
        // 1. Memory-efficient streaming hash evaluation
        String currentHash = computeInputStreamHash(fileResource.getInputStream());

        List<DocChunkRegistry> existingChunks = registryRepository.findByDocId(docId);
        if (!existingChunks.isEmpty() && existingChunks.get(0).getContentHash().equals(currentHash)) {
            return "Execution Bypass: Document content hash unchanged.";
        }

        // 2. Atomic deletion of stale vectors and relational mappings
        if (!existingChunks.isEmpty()) {
            List<String> oldVectorIds = existingChunks.stream()
                    .map(DocChunkRegistry::getChunkVectorId)
                    .collect(Collectors.toList());
            
            // Delete old vectors
            vectorStore.delete(oldVectorIds);
            registryRepository.deleteByDocId(docId);
        }

        // 3. Document Processing & Structural Chunking
        TikaDocumentReader reader = new TikaDocumentReader(fileResource);
        List<Document> rawDocuments = reader.get();

        TokenTextSplitter splitter = new TokenTextSplitter(500, 100, 5, 10000, true);
        List<Document> chunks = splitter.apply(rawDocuments);

        for (Document chunk : chunks) {
            chunk.getMetadata().put("docId", docId);
            chunk.getMetadata().put("source", fileResource.getFilename());
        }

        // 4. Persistence to PGVector and Index Registry Tracker
        vectorStore.accept(chunks);

        for (Document chunk : chunks) {
            DocChunkRegistry entry = new DocChunkRegistry();
            entry.setDocId(docId);
            entry.setChunkVectorId(chunk.getId());
            entry.setContentHash(currentHash);
            registryRepository.save(entry);
        }

        return "Successfully processed and stored " + chunks.size() + " segments.";
    }

    public String askLocalModel(String question) {
        return this.chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    private String computeInputStreamHash(InputStream inputStream) throws NoSuchAlgorithmException, IOException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] byteArray = new byte[8192];
        int bytesCount;
        while ((bytesCount = inputStream.read(byteArray)) != -1) {
            digest.update(byteArray, 0, bytesCount);
        }
        inputStream.close();
        return HexFormat.of().formatHex(digest.digest());
    }
}
