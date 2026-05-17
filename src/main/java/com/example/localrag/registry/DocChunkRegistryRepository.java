package com.example.localrag.registry;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocChunkRegistryRepository extends JpaRepository<DocChunkRegistry, DocChunkRegistryId> {

    List<DocChunkRegistry> findByDocId(String docId);

    void deleteByDocId(String docId);
}
