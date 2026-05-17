package com.example.localrag.registry;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "doc_chunk_registry")
@IdClass(DocChunkRegistryId.class)
public class DocChunkRegistry {

    @Id
    @Column(name = "doc_id", nullable = false)
    private String docId;

    @Id
    @Column(name = "chunk_vector_id", nullable = false)
    private String chunkVectorId;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "indexed_at", nullable = false)
    private LocalDateTime indexedAt;

    @PrePersist
    protected void onCreate() {
        indexedAt = LocalDateTime.now();
    }

    public String getDocId() {
        return docId;
    }

    public void setDocId(String docId) {
        this.docId = docId;
    }

    public String getChunkVectorId() {
        return chunkVectorId;
    }

    public void setChunkVectorId(String chunkVectorId) {
        this.chunkVectorId = chunkVectorId;
    }

    public String getContentHash() {
        return contentHash;
    }

    public void setContentHash(String contentHash) {
        this.contentHash = contentHash;
    }

    public LocalDateTime getIndexedAt() {
        return indexedAt;
    }

    public void setIndexedAt(LocalDateTime indexedAt) {
        this.indexedAt = indexedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocChunkRegistry that = (DocChunkRegistry) o;
        return Objects.equals(docId, that.docId) &&
               Objects.equals(chunkVectorId, that.chunkVectorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(docId, chunkVectorId);
    }
}
