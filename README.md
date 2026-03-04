# custom in-memory cache

a thread-safe, generic LRU cache implementation in java with ttl support, eviction tracking, and hit rate stats.

## features
- LRU eviction via `LinkedHashMap` with access-order mode
- per-entry TTL (time-to-live) expiry
- `getOrCompute` — load-on-miss pattern
- hit/miss/eviction/expiration stats with hit rate
- thread-safe via `synchronized` methods
- `cleanupExpired()` for manual cache sweeping

## tech stack
- java 17
- junit 5

## how to use
```java
Cache<String, String> cache = new InMemoryCache<>(100);

// basic
cache.put("key", "value");
cache.get("key"); // "value"

// with TTL (milliseconds)
cache.put("session", "token", 5000);

// load on miss
String val = cache.getOrCompute("key", () -> expensiveLoad());

// stats
cache.getHits();
cache.getMisses();
cache.hitRate();
```

## run demo
```bash
mvn exec:java -Dexec.mainClass="com.ibrakhim2906.Main"
```

## run tests
```bash
mvn test
```
