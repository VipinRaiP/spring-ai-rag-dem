package com.example.localrag.registry;

import java.io.Serializable;
import java.util.Objects;

public class DocChunkRegistryId implements Serializable {
    private String docId;
    private String chunkVectorId;

    public DocChunkRegistryId() {}

    public DocChunkRegistryId(String docId, String chunkVectorId) {
        this.docId = docId;
        this.chunkVectorId = chunkVectorId;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DocChunkRegistryId that = (DocChunkRegistryId) o;
        return Objects.equals(docId, that.docId) &&
               Objects.equals(chunkVectorId, that.chunkVectorId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(docId, chunkVectorId);
    }
}
