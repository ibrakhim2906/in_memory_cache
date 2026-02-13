package com.ibrakhim2906;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

public class InMemoryCache<K, V> {

    // stats
    private Long hits;
    private Long misses;
    private Long evictions;
    private Long expirations;

    private Map<K, CacheEntry<V>> store;
    private final int capacity;

    public InMemoryCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity cannot be less or equal to 0");
        }
        store = new LinkedHashMap<>(capacity, 0.75f, true);
        this.capacity = capacity;

        this.hits=0L;
        this.misses=0L;
        this.evictions=0L;
        this.expirations=0L;
    }

    public InMemoryCache() {
        this(1000);
    }

    public synchronized void put(K key, V value) {
        store.put(key, new CacheEntry<>(value, 0L));
        evictIfNeeded();
    }

    public synchronized void put(K key, V value, long ttlMillis) {
        if (ttlMillis <= 0) {
            store.remove(key);
            return;
        }

        store.put(key, new CacheEntry<>(value, System.currentTimeMillis() + ttlMillis));

        evictIfNeeded();
    }

    public synchronized V get(K key) {
        CacheEntry<V> cacheEntry = store.get(key);

        if (cacheEntry == null) {
            misses++;
            return null;
        }

        if (cacheEntry.isExpired()) {
            misses++;
            expirations++;
            store.remove(key);
            return null;
        }

        hits++;
        return cacheEntry.getValue();
    }

    public synchronized void remove(K key) {
        store.remove(key);
    }

    public synchronized int size() {
        return store.size();
    }

    public synchronized int cleanupExpired() {
        int counter=0;
        Iterator<Map.Entry<K, CacheEntry<V>>> iterator = store.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<K, CacheEntry<V>> entry = iterator.next();
            if (entry.getValue().isExpired()) {
                iterator.remove();
                counter++;
                expirations++;
            }
        }
        return counter;
    }

    public synchronized V getOrCompute(K key, Supplier<V> loader) {
        V cached = get(key);

        if (cached!=null) {
            return cached;
        }

        V value = loader.get();

        if (value!=null) {
            put(key, value);
            return value;
        }

        return null;
    }

    public synchronized V getOrCompute(K key, Long ttlMillis, Supplier<V> loader) {
        V cached = get(key);

        if (cached!=null) {
            return cached;
        }

        V value = loader.get();

        if (value!=null) {
            put(key, value, ttlMillis);
            return value;
        }

        return null;
    }

    // HELPERS
    private void evictIfNeeded() {
        while (store.size() > capacity) {
            evictions++;
            store.remove(firstEntryKey());
        }
    }

    private K firstEntryKey() {
        return store.entrySet().iterator().next().getKey();
    }

    public Long getHits() {
        return hits;
    }

    public Long getExpirations() {
        return expirations;
    }

    public Long getMisses() {
        return misses;
    }

    public Long getEvictions() {
        return evictions;
    }

    public double hitRate() {
        return (double) hits/(hits+misses);
    }
}