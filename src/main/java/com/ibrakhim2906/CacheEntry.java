package com.ibrakhim2906;

public class CacheEntry<V> {

    private final V value;
    private final long expiresAt;

    public CacheEntry(V value, long expiresAt) {
        this.value=value;
        this.expiresAt=expiresAt;

    }

    public V getValue() {

        return value;
    }

    public long getExpiresAt() {

        return expiresAt;
    }

    public boolean isExpired() {

        if (expiresAt == 0) {
            return false;
        }

        return System.currentTimeMillis() >= getExpiresAt();
    }

}
