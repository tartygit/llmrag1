package com.example.tiplus.repository;

import com.example.tiplus.model.TiplusDocument;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TiplusDocumentRepository extends JpaRepository<TiplusDocument, Long> {
}
