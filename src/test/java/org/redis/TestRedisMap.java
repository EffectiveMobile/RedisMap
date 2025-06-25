package org.redis;

import org.junit.jupiter.api.*;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.embedded.RedisServer;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class TestRedisMap {
    private static RedisServer redisServer;
    private RedisMap redisMap;

    @BeforeAll
    static void setUpAll() throws IOException {
        redisServer = new RedisServer(6379);
        redisServer.start();
    }

    @AfterAll
    static void tearDownAll() {
        redisServer.stop();
    }

    @BeforeEach
    void setUp() {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        poolConfig.setMaxTotal(128);
        JedisPool jedisPool = new JedisPool(poolConfig, "localhost", 6379);
        redisMap = new RedisMap("testMap", jedisPool);

        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del("testMap");
        }
    }

    @AfterEach
    void tearDown() {
        redisMap.close();
    }

    @Test
    void testConstructorWithJedisPool() {
        assertNotNull(redisMap);
    }

    @Test
    void testConstructorWithHostAndPort() {
        RedisMap map = new RedisMap("testMap2", "localhost", 6379);
        assertNotNull(map);
        map.close();
    }

    @Test
    void testConstructorDefault() {
        RedisMap map = new RedisMap("testMap3");
        assertNotNull(map);
        map.close();
    }

    @Test
    void testSize() {
        assertEquals(0, redisMap.size());

        redisMap.put("key1", "value1");
        assertEquals(1, redisMap.size());

        redisMap.put("key2", "value2");
        assertEquals(2, redisMap.size());
    }

    @Test
    void testIsEmpty() {
        assertTrue(redisMap.isEmpty());

        redisMap.put("key1", "value1");
        assertFalse(redisMap.isEmpty());

        redisMap.remove("key1");
        assertTrue(redisMap.isEmpty());
    }

    @Test
    void testContainsKey() {
        assertFalse(redisMap.containsKey("nonexistent"));

        redisMap.put("existing", "value");
        assertTrue(redisMap.containsKey("existing"));
        assertFalse(redisMap.containsKey("nonexistent"));
    }

    @Test
    void testContainsKeyWithNull() {
        assertThrows(NullPointerException.class, () -> redisMap.containsKey(null));
    }

    @Test
    void testContainsValue() {
        assertFalse(redisMap.containsValue("nonexistent"));

        redisMap.put("key1", "existingValue");
        assertTrue(redisMap.containsValue("existingValue"));
        assertFalse(redisMap.containsValue("nonexistent"));
    }

    @Test
    void testContainsValueWithNull() {
        assertThrows(NullPointerException.class, () -> redisMap.containsValue(null));
    }

    @Test
    void testGet() {
        assertNull(redisMap.get("nonexistent"));

        redisMap.put("key1", "value1");
        assertEquals("value1", redisMap.get("key1"));
    }

    @Test
    void testGetWithNull() {
        assertThrows(NullPointerException.class, () -> redisMap.get(null));
    }

    @Test
    void testPut() {
        assertNull(redisMap.put("key1", "value1"));
        assertEquals("value1", redisMap.put("key1", "value2"));
        assertEquals("value2", redisMap.get("key1"));
    }

    @Test
    void testPutWithNullKey() {
        assertThrows(NullPointerException.class, () -> redisMap.put(null, "value"));
    }

    @Test
    void testPutWithNullValue() {
        assertThrows(NullPointerException.class, () -> redisMap.put("key", null));
    }

    @Test
    void testRemove() {
        redisMap.put("key1", "value1");
        assertEquals("value1", redisMap.remove("key1"));
        assertNull(redisMap.remove("key1"));
    }

    @Test
    void testRemoveWithNull() {
        assertThrows(NullPointerException.class, () -> redisMap.remove(null));
    }

    @Test
    void testPutAll() {
        Map<String, String> input = new HashMap<>();
        input.put("key1", "value1");
        input.put("key2", "value2");
        input.put("key3", "value3");

        redisMap.putAll(input);

        assertEquals(3, redisMap.size());
        assertEquals("value1", redisMap.get("key1"));
        assertEquals("value2", redisMap.get("key2"));
        assertEquals("value3", redisMap.get("key3"));

        // Проверяем, что существующие значения перезаписываются
        Map<String, String> update = new HashMap<>();
        update.put("key1", "newValue1");
        update.put("key4", "value4");

        redisMap.putAll(update);

        assertEquals(4, redisMap.size());
        assertEquals("newValue1", redisMap.get("key1")); // Проверяем обновление
        assertEquals("value4", redisMap.get("key4")); // Проверяем добавление
    }

    @Test
    void testPutAllWithNull() {
        assertThrows(NullPointerException.class, () -> redisMap.putAll(null));
    }

    @Test
    void testClear() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertEquals(2, redisMap.size());
        redisMap.clear();
        assertEquals(0, redisMap.size());
    }

    @Test
    void testKeySet() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<String> keys = redisMap.keySet();
        assertEquals(2, keys.size());
        assertTrue(keys.contains("key1"));
        assertTrue(keys.contains("key2"));
    }

    @Test
    void testValues() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Collection<String> values = redisMap.values();
        assertEquals(2, values.size());
        assertTrue(values.contains("value1"));
        assertTrue(values.contains("value2"));
    }

    @Test
    void testEntrySet() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();
        assertEquals(2, entries.size());

        Map<String, String> resultMap = new HashMap<>();
        for (Map.Entry<String, String> entry : entries) {
            resultMap.put(entry.getKey(), entry.getValue());
        }

        assertEquals("value1", resultMap.get("key1"));
        assertEquals("value2", resultMap.get("key2"));
    }

    @Test
    void testExpire() throws InterruptedException {
        redisMap.put("key1", "value1");
        assertTrue(redisMap.expire(1));

        TimeUnit.SECONDS.sleep(2);
        assertEquals(0, redisMap.size());
    }

    @Test
    void testExpireAt() throws InterruptedException {
        redisMap.put("key1", "value1");
        long unixTime = System.currentTimeMillis() / 1000 + 1;
        assertTrue(redisMap.expireAt(unixTime));

        TimeUnit.SECONDS.sleep(2);
        assertEquals(0, redisMap.size());
    }

    @Test
    void testTtl() {
        redisMap.put("key1", "value1");
        redisMap.expire(60);

        long ttl = redisMap.ttl();
        assertTrue(ttl > 0 && ttl <= 60);
    }

    @Test
    void testTtlNoExpire() {
        redisMap.put("key1", "value1");
        assertEquals(-1, redisMap.ttl());
    }
}