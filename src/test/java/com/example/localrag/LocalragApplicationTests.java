package com.example.localrag;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class LocalragApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        jdbcTemplate.execute("TRUNCATE TABLE doc_chunk_registry CASCADE");
        jdbcTemplate.execute("TRUNCATE TABLE vector_store CASCADE");
    }

    @Test
    void testEndToEndRagFlow() {
        // 1. Prepare dummy document content
        String fileContent = "The enterprise system enforces a strict memory footprint limit. The combined model allocations must remain bounded below 4.5 GB total runtime execution space.";
        
        // We override getFilename() so that Tika knows how to parse it, and WebClient maps it properly as a file.
        ByteArrayResource fileResource = new ByteArrayResource(fileContent.getBytes()) {
            @Override
            public String getFilename() {
                return "dummy-policy.txt";
            }
        };

        // 2. Upload the document
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("docId", "dummy-doc-01");
        body.add("file", fileResource);

        HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

        ResponseEntity<String> uploadResponse = restTemplate.postForEntity(
                "/api/v1/rag/document/upload", requestEntity, String.class);

        assertThat(uploadResponse.getStatusCode().is2xxSuccessful())
                .withFailMessage("Upload failed: " + uploadResponse.getBody())
                .isTrue();
        assertThat(uploadResponse.getBody()).contains("Successfully processed");

        // 3. Query the RAG engine
        String query = "What is the strict memory footprint limit for the combined model allocations?";
        ResponseEntity<String> queryResponse = restTemplate.getForEntity(
                "/api/v1/rag/query?q={query}", String.class, query);

        assertThat(queryResponse.getStatusCode().is2xxSuccessful())
                .withFailMessage("Query failed: " + queryResponse.getBody())
                .isTrue();
        
        String answer = queryResponse.getBody();
        assertThat(answer).isNotNull();
        
        // Assert that the answer correctly retrieved the context and mentions 4.5 GB
        assertThat(answer).containsIgnoringCase("4.5 GB");
    }

}
