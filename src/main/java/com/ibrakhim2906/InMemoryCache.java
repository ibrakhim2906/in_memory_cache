package com.ibrakhim2906;

import java.util.LinkedHashMap;
import java.util.Map;

public class InMemoryCache<K, V> {

    private Map<K, CacheEntry<V>> store;
    private final int capacity;

    public InMemoryCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity cannot be less or equal to 0");
        }
        store = new LinkedHashMap<>(capacity, 0.75f, true);
        this.capacity = capacity;
    }

    public InMemoryCache() {
        this(1000);
    }

    public void put(K key, V value) {
        store.put(key, new CacheEntry<V>(value, 0L));

        evictIfNeeded();
    }

    public void put(K key, V value, long ttlMillis) {
        if (ttlMillis <= 0) {
            store.remove(key);
            return;
        }

        store.put(key, new CacheEntry<V>(value, System.currentTimeMillis() + ttlMillis));

        evictIfNeeded();
    }

    public V get(K key) {
        CacheEntry<V> cacheEntry = store.get(key);

        if (cacheEntry == null) {
            return null;
        }

        if (cacheEntry.isExpired()) {
            store.remove(key);
            return null;
        }

        return cacheEntry.getValue();
    }

    public void remove(K key) {
        store.remove(key);
    }

    public int size() {
        return store.size();
    }

    // HELPERS
    private void evictIfNeeded() {
        if (store.size() > capacity) {
            store.remove(firstEntryKey());
        }
    }
    private K firstEntryKey() {
        return store.entrySet().iterator().next().getKey();
    }


}