package com.ibrakhim2906;

import java.util.function.Supplier;

public interface Cache<K, V> {
    void put(K key, V value);

    void put(K key, V value, long ttlMillis);

    V get(K key);

    void remove(K key);

    int size();

    int cleanupExpired();

    V getOrCompute(K key, Supplier<V> loader);

    V getOrCompute(K key, Long ttlMillis, Supplier<V> loader);

    long getHits();

    long getMisses();

    long getEvictions();

    long getExpirations();

    double hitRate();
}
