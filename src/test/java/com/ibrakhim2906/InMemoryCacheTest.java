package com.ibrakhim2906;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import org.junit.jupiter.api.Test;

class InMemoryCacheTest {

    @Test // CACHE EVICTION TEST
    void cacheEvictionTest() {
        InMemoryCache<Integer, String> cache = new InMemoryCache<>(2);

        for (int i = 0; i < 3; i++) {
            cache.put(i, "test");
        }

        assertNull(cache.get(0));
        assertNotNull(cache.get(1));
        assertNotNull(cache.get(2));
        assertEquals(2, cache.size());
    }

    @Test // SHUFFLED CACHE EVICTION TEST
    void lruEvictionTestFollowed() {
        InMemoryCache<Integer, String> cache = new InMemoryCache<>(2);

        for (int i = 0; i < 2; i++) {
            cache.put(i, "test");
        }

        // make 1 key lru
        cache.get(0);

        cache.put(2, "test");
        // at this point eviction should remove key 1 not 0

        assertNull(cache.get(1));
        assertNotNull(cache.get(0));
        assertNotNull(cache.get(2));
        assertEquals(2, cache.size());
    }

    @Test // GET METHOD REMOVES ENTRY IF EXPIRED TEST
    void expiredCacheEntryOnGetMethodIsRemoved() throws InterruptedException {
        InMemoryCache<Integer, String> cache = new InMemoryCache<>(1);

        cache.put(0, "test", 50);

        Thread.sleep(100);

        assertNull(cache.get(0));
    }

    @Test // THREAD SAFETY TEST
    void threadSafetyTest() throws Exception {
        InMemoryCache<Integer, String> cache = new InMemoryCache<>(50);

        ExecutorService executorService = Executors.newFixedThreadPool(10);
        List<Future<?>> futures = new ArrayList<>();

        for (int i = 0; i < 10; i++) {
            futures.add(
                executorService.submit(() -> {
                    ThreadLocalRandom rnd = ThreadLocalRandom.current();
                    for (int j = 0; j < 10000; j++) {
                        Integer key = rnd.nextInt(0, 201);

                        int op = rnd.nextInt(3);
                        if (op == 1) {
                            cache.put(key, "info");
                        } else if (op == 2) {
                            cache.get(key);
                        } else {
                            cache.remove(key);
                        }
                    }
                })
            );
        }

        for (Future<?> f : futures) {
            f.get();
        }

        executorService.shutdown();
        assertTrue(cache.size() >= 0 && cache.size() <= 50);
    }

    @Test // CLEAN UP METHOD TEST
    void cleanUpTest() throws InterruptedException {
        InMemoryCache<Integer, String> cache = new InMemoryCache<>(3);
        cache.put(0, "info", 50);
        cache.put(1, "info", 50);
        cache.put(2, "info");

        Thread.sleep(100);

        int removed = cache.cleanupExpired();

        assertEquals(2, removed);
        assertEquals(1, cache.size());
    }

    @Test // GetOrCompute
    void getOrComputeOnce() {
        AtomicInteger counter = new AtomicInteger();

        InMemoryCache<Integer, String> cache = new InMemoryCache<>(2);

        Supplier<String> loader = () -> {
            counter.incrementAndGet();
            return "info";
        };

        cache.getOrCompute(1, loader);
        cache.getOrCompute(1, loader);

        assertEquals(1, cache.size());
        assertEquals(1, counter.get());
        assertEquals("info", cache.get(1));
    }

    @Test // GetOrCompute with ttl
    void getOrComputeOnceWithTTL() throws InterruptedException {
        AtomicInteger counter = new AtomicInteger();

        InMemoryCache<Integer, String> cache = new InMemoryCache<>();

        Supplier<String> loader = () -> {
            counter.incrementAndGet();
            return "info";
        };

        cache.getOrCompute(1, 100L, loader);
        cache.getOrCompute(1, 100L, loader);

        assertEquals(1, cache.size());

        Thread.sleep(100);

        cache.getOrCompute(1, 100L, loader);

        assertEquals(2, counter.get());
    }
}
