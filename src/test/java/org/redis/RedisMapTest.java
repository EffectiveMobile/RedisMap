package org.redis;

import org.junit.jupiter.api.*;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import redis.clients.jedis.Jedis;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
class RedisMapTest {

    @Container
    private static final GenericContainer<?> container =
            new GenericContainer<>(DockerImageName.parse("redis:latest")).withExposedPorts(6379);
    private RedisMap redisMap;
    private Jedis jedis;

    @AfterAll
    static void shutdown() {
        container.close();
    }

    @BeforeEach
    void setUp() {
        String host = container.getHost();
        int port = container.getFirstMappedPort();
        jedis = new Jedis(host, port);
        redisMap = new RedisMap(jedis, "test");
    }

    @AfterEach
    void tearDown() {
        if (redisMap != null) {
            redisMap.clear();
            redisMap.close();
        }
        if (jedis != null) {
            jedis.close();
        }
    }

    @Test
    @DisplayName("entrySet() should reflect Redis and buffer correctly")
    void entrySet_shouldReflectRedisAndBuffer() {
        // Given: data in Redis
        jedis.set("test:name", "Alice");
        jedis.set("test:age", "30");

        redisMap.put("age", "31");
        redisMap.remove("temp"); // not exists
        redisMap.put("status", "active");

        // Then
        Set<Map.Entry<String, String>> entries = redisMap.entrySet();
        assertTrue(entries.contains(Map.entry("name", "Alice")));
        assertTrue(entries.contains(Map.entry("age", "31")));
        assertTrue(entries.contains(Map.entry("status", "active")));
        assertFalse(entries.stream().anyMatch(e -> "temp".equals(e.getKey())), "temp should be removed");
        assertEquals(3, entries.size());
    }

    @Test
    @DisplayName("put() and remove() should return previous value from buffer")
    void putAndRemove_shouldReturnPreviousValue() {
        assertNull(redisMap.put("key", "v1"));
        assertEquals("v1", redisMap.put("key", "v2"));
        assertEquals("v2", redisMap.remove("key"));
        assertNull(redisMap.remove("key"));
    }

    @Test
    @DisplayName("get() should return buffered value, not Redis")
    void get_shouldPreferBuffer() {
        jedis.set("test:flag", "old");
        redisMap.put("flag", "new");
        assertEquals("new", redisMap.get("flag"));
    }

    @Test
    @DisplayName("flushBuffer() should sync buffer to Redis and clear buffer state")
    void flushBuffer_shouldSyncToRedisAndClearBuffer() {
        // Given: buffer has updates
        redisMap.put("x", "X");
        redisMap.remove("y");
        jedis.set("test:y", "Y");

        redisMap.flushBuffer();

        assertEquals("X", jedis.get("test:x"), "Key 'x' should be written to Redis");
        assertNull(jedis.get("test:y"), "Key 'y' should be deleted from Redis");

        assertEquals("X", redisMap.get("x"), "get() should return value from Redis after flush");
        assertNull(redisMap.get("y"), "get() should return null for deleted key");

        assertTrue(redisMap.containsKey("x"), "Map should contain 'x' after flush");
        assertFalse(redisMap.containsKey("y"), "Map should not contain 'y' after removal");

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();
        assertTrue(entries.contains(Map.entry("x", "X")), "entrySet should include 'x'");
        assertFalse(entries.stream().anyMatch(e -> "y".equals(e.getKey())), "entrySet should not include 'y'");
    }

    @Test
    @DisplayName("close() should flush and close own connection")
    void close_shouldFlushAndClose() {
        RedisMap localMap = new RedisMap("localhost", container.getFirstMappedPort(), "tmp");

        localMap.put("data", "final");
        localMap.close(); // flush + close

        try (Jedis check = new Jedis("localhost", container.getFirstMappedPort())) {
            assertEquals("final", check.get("tmp:data"));
        }
    }

    @Test
    @DisplayName("putAll() should rollback on null key")
    void putAll_shouldRollbackOnNull() {
        redisMap.put("safe", "ok");

        Map<String, String> withNull = new HashMap<>();
        withNull.put("valid", "value");
        withNull.put(null, "bad"); // NPE

        assertThrows(NullPointerException.class, () -> redisMap.putAll(withNull));
        assertEquals("ok", redisMap.get("safe"));
        assertNull(redisMap.get("valid")); // rollback
    }

    @Test
    @DisplayName("clear() should remove all prefixed keys from Redis")
    void clear_shouldRemovePrefixedKeys() {
        jedis.set("test:a", "1");
        jedis.set("test:b", "2");
        jedis.set("other:c", "3"); // not affected

        redisMap.clear();

        assertNull(jedis.get("test:a"));
        assertNull(jedis.get("test:b"));
        assertEquals("3", jedis.get("other:c"));
    }

    @Test
    @DisplayName("methods should throw NPE on null key")
    void shouldThrowOnNullKey() {
        assertAll(
                () -> assertThrows(NullPointerException.class, () -> redisMap.get(null)),
                () -> assertThrows(NullPointerException.class, () -> redisMap.put(null, "v")),
                () -> assertThrows(NullPointerException.class, () -> redisMap.remove(null)),
                () -> assertThrows(NullPointerException.class, () -> redisMap.containsKey(null))
        );
    }

    @Test
    @DisplayName("different prefixes should not interfere")
    void prefix_shouldIsolateNamespaces() {
        RedisMap map1 = new RedisMap(jedis, "user");
        RedisMap map2 = new RedisMap(jedis, "session");

        map1.put("id", "1");
        map2.put("id", "abc");

        map1.flushBuffer();
        map2.flushBuffer();
        assertEquals("1", jedis.get("user:id"));
        assertEquals("abc", jedis.get("session:id"));
    }

}
