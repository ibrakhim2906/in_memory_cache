package com.ibrakhim2906;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== InMemoryCache Demo ===\n");

        Cache<String, String> cache = new InMemoryCache<>(3);

        // Basic put and get
        cache.put("user:1", "Alice");
        cache.put("user:2", "Bob");
        cache.put("user:3", "Charlie");
        System.out.println("user:1 -> " + cache.get("user:1"));
        System.out.println("user:2 -> " + cache.get("user:2"));

        // LRU eviction — cache is full, adding a 4th entry evicts the LRU
        cache.put("user:4", "Dave");
        System.out.println("\n--- After LRU eviction (capacity=3) ---");
        System.out.println("user:3 evicted: " + (cache.get("user:3") == null));
        System.out.println("user:4 -> " + cache.get("user:4"));

        // TTL expiry
        cache.put("session:abc", "token123", 200);
        System.out.println("\n--- TTL expiry (200ms) ---");
        System.out.println("Before expiry: " + cache.get("session:abc"));
        Thread.sleep(300);
        System.out.println("After expiry:  " + cache.get("session:abc"));

        // getOrCompute
        System.out.println("\n--- getOrCompute ---");
        String val = cache.getOrCompute("user:1", () -> {
            System.out.println("(loader called)");
            return "Alice";
        });
        System.out.println("user:1 -> " + val);

        // Stats
        System.out.println("\n--- Stats ---");
        System.out.println("Hits:       " + cache.getHits());
        System.out.println("Misses:     " + cache.getMisses());
        System.out.println("Evictions:  " + cache.getEvictions());
        System.out.println("Expirations:" + cache.getExpirations());
        System.out.printf("Hit rate:   %.0f%%%n", cache.hitRate() * 100);
    }
}
