package com.example.lps.dto;

import java.time.Instant;
import java.util.Map;

/**
 * Represents a price record with an identifier, timestamp, and payload.
 */
public class PriceRecord {
    public final String id;
    public final Instant asOf;
    public final Object payload;

    public PriceRecord(String id, Instant asOf, Object payload) {
        this.id = id;
        this.asOf = asOf;
        this.payload = payload;
    }
}
