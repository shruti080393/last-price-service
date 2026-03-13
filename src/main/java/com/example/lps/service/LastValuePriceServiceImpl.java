package com.example.lps.service;

import com.example.lps.dto.PriceRecord;

import java.util.*;

/**
 * Implementation of LastValuePriceService that manages last-value price records in batches.
 */
public class LastValuePriceServiceImpl implements LastValuePriceService {

    private final Map<String, PriceRecord> store = new HashMap<>();
    private final Map<String, PriceRecord> staging = new HashMap<>();
    private UUID activeBatchId = null;

    /**
     * Starts a new batch and returns its unique identifier.
     *
     * @return the UUID of the started batch
     * @throws IllegalStateException if a batch is already in progress
     */
    @Override
    public synchronized UUID startBatch() {
        if (activeBatchId != null) {
            throw new IllegalStateException("A batch is already in progress.");
        }
        activeBatchId = UUID.randomUUID();
        staging.clear();
        return activeBatchId;
    }

    /**
     * Uploads a chunk of price records to the active batch.
     *
     * @param batchId the UUID of the batch
     * @param records the list of price records to upload
     * @throws IllegalStateException if there is no active batch with the given ID
     */
    @Override
    public synchronized void uploadChunk(UUID batchId, List<PriceRecord> records) {
        ensureActive(batchId);

        for (PriceRecord r : records) {
            staging.merge(r.id, r,
                    (oldR, newR) -> newR.asOf.isAfter(oldR.asOf) ? newR : oldR
            );
        }
    }

    /**
     * Completes the active batch, committing the staged records to the main store.
     *
     * @param batchId the UUID of the batch
     * @throws IllegalStateException if there is no active batch with the given ID
     */
    @Override
    public synchronized void completeBatch(UUID batchId) {
        ensureActive(batchId);

        // move latest values into the committed store
        for (PriceRecord r : staging.values()) {
            store.merge(r.id, r,
                    (oldR, newR) -> newR.asOf.isAfter(oldR.asOf) ? newR : oldR
            );
        }

        activeBatchId = null;
        staging.clear();
    }

    /**
     * Cancels the active batch, discarding any staged records.
     *
     * @param batchId the UUID of the batch
     * @throws IllegalStateException if there is no active batch with the given ID
     */
    @Override
    public synchronized void cancelBatch(UUID batchId) {
        ensureActive(batchId);
        activeBatchId = null;
        staging.clear();
    }

    /**
     * Retrieves the last price record for the given ID.
     *
     * @param id the ID of the price record
     * @return an Optional containing the last price record if it exists, or empty if not found
     */
    @Override
    public synchronized Optional<PriceRecord> getLastPrice(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /**
     * Ensures that the provided batch ID matches the active batch.
     *
     * @param batchId the UUID of the batch to check
     * @throws IllegalStateException if there is no active batch with the given ID
     */
    private void ensureActive(UUID batchId) {
        if (activeBatchId == null || !activeBatchId.equals(batchId)) {
            throw new IllegalStateException("No active batch with id: " + batchId);
        }
    }
}
