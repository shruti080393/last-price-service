package com.example.lps.service;

import com.example.lps.dto.PriceRecord;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for managing last-value price records in batches.
 */
public interface LastValuePriceService {
    UUID startBatch();
    void uploadChunk(UUID batchId, List<PriceRecord> records);
    void completeBatch(UUID batchId);
    void cancelBatch(UUID batchId);
    Optional<PriceRecord> getLastPrice(String id);
}
