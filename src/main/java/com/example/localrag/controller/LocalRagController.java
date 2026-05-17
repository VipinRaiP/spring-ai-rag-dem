package com.example.localrag.controller;

import com.example.localrag.service.LocalRagService;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/v1/rag")
public class LocalRagController {
    private final LocalRagService ragService;

    public LocalRagController(LocalRagService ragService) {
        this.ragService = ragService;
    }

    @PostMapping(value = "/document/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile(@RequestParam("docId") String docId, 
                                             @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(ragService.ingestDocument(docId, file.getResource()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Processing Fault: " + e.getMessage());
        }
    }

    @GetMapping("/query")
    public ResponseEntity<String> queryEngine(@RequestParam("q") String question) {
        return ResponseEntity.ok(ragService.askLocalModel(question));
    }
}
