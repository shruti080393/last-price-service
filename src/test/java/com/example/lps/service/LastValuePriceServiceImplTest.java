package com.example.lps.service;

import com.example.lps.dto.PriceRecord;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class LastValuePriceServiceImplTest {

    @Test
    void testBasicFlow() {
        LastValuePriceServiceImpl svc = new LastValuePriceServiceImpl();

        UUID batch = svc.startBatch();
        svc.uploadChunk(batch, List.of(
                new PriceRecord("A", Instant.parse("2020-01-01T00:00:00Z"), 100)
        ));
        svc.completeBatch(batch);

        assertEquals(100, svc.getLastPrice("A").get().payload);
    }

    @Test
    void shouldKeepLatestPrice() {
        LastValuePriceServiceImpl svc = new LastValuePriceServiceImpl();

        UUID batch = svc.startBatch();
        svc.uploadChunk(batch, List.of(
                new PriceRecord("A", Instant.parse("2020-01-01T00:00:00Z"), 100),
                new PriceRecord("A", Instant.parse("2020-01-02T00:00:00Z"), 200)
        ));
        svc.completeBatch(batch);

        assertEquals(200, svc.getLastPrice("A").get().payload);
    }

    @Test
    void testCancel() {
        LastValuePriceServiceImpl svc = new LastValuePriceServiceImpl();

        UUID batch = svc.startBatch();
        svc.uploadChunk(batch, List.of(
                new PriceRecord("Z", Instant.now(), 999)
        ));
        svc.cancelBatch(batch);

        assertTrue(svc.getLastPrice("Z").isEmpty());
    }

    @Test
    void shouldSupportParallelUploads() throws Exception {
        LastValuePriceServiceImpl service = new LastValuePriceServiceImpl();
        UUID batch = service.startBatch();
        ExecutorService executor = Executors.newFixedThreadPool(4);
        Runnable task = () -> service.uploadChunk(batch,
                List.of(new PriceRecord("IBM", Instant.now(), 100))
        );
        for (int i = 0; i < 10; i++) {
            executor.submit(task);
        }
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);
        service.completeBatch(batch);
        assertFalse(service.getLastPrice("IBM").isEmpty());
    }
}
