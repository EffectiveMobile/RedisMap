package org.redis.map;

import org.junit.jupiter.api.*;
import redis.clients.jedis.Jedis;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RedisMapTest {

    private Jedis jedis;
    private RedisMap redisMap;

    @BeforeAll
    void setUpAll() {
        jedis = new Jedis("localhost", 6379);
    }

    /**
     * for clearing db
     */
    @BeforeEach
    void setUp() {
        jedis.flushDB();
        redisMap = new RedisMap(jedis);
    }

    @AfterAll
    void tearDownAll() {
        jedis.close();
    }

    @Test
    void testPutAndGet() {
        redisMap.put("k1", "v1");
        assertEquals("v1", redisMap.get("k1"));
    }

    @Test
    void testPutReturnsOldValue() {
        redisMap.put("k1", "v1");
        String old = redisMap.put("k1", "v2");
        assertEquals("v1", old);
        assertEquals("v2", redisMap.get("k1"));
    }

    @Test
    void testContainsKey() {
        redisMap.put("name", "name1");
        assertTrue(redisMap.containsKey("name"));
        assertFalse(redisMap.containsKey("noname"));
    }

    @Test
    void testContainsValue() {
        redisMap.put("first", "firstValue");
        assertTrue(redisMap.containsValue("firstValue"));
        assertFalse(redisMap.containsValue("secondValue"));
    }

    @Test
    void testRemove() {
        redisMap.put("temp", "123");
        String oldValue = redisMap.remove("temp");
        assertEquals("123", oldValue);
        assertFalse(redisMap.containsKey("temp"));
    }

    @Test
    void testPutAll() {
        Map<String, String> bulk = Map.of("a", "1", "b", "2");
        redisMap.putAll(bulk);
        assertEquals(2, redisMap.size());
        assertEquals("1", redisMap.get("a"));
    }

    @Test
    void testClear() {
        redisMap.put("x", "1");
        redisMap.put("y", "2");
        redisMap.clear();
        assertEquals(0, redisMap.size());
    }

    @Test
    void testKeySet() {
        redisMap.put("k1", "v1");
        redisMap.put("k2", "v2");
        Set<String> keys = redisMap.keySet();
        assertTrue(keys.containsAll(List.of("k1", "k2")));
    }

    @Test
    void testValues() {
        redisMap.put("k1", "v1");
        redisMap.put("k2", "v2");
        Collection<String> values = redisMap.values();
        assertTrue(values.containsAll(List.of("v1", "v2")));
    }

    @Test
    void testEntrySet() {
        redisMap.put("k1", "v1");
        redisMap.put("k2", "v2");
        Set<Map.Entry<String, String>> entries = redisMap.entrySet();
        assertTrue(entries.contains(Map.entry("k1", "v1")));
        assertTrue(entries.contains(Map.entry("k2", "v2")));
    }

    @Test
    void testIsEmptyAndSize() {
        assertTrue(redisMap.isEmpty());
        redisMap.put("key", "val");
        assertEquals(1, redisMap.size());
        assertFalse(redisMap.isEmpty());
    }

    @Test
    void testBasicOperations() {
        RedisMap map = new RedisMap(jedis);

        // Put and Get
        map.put("key1", "value1");
        assertEquals("value1", map.get("key1"));

        // Remove
        map.remove("key1");
        assertNull(map.get("key1"));

        // Size
        map.put("key1", "value1");
        map.put("key2", "value2");
        assertEquals(2, map.size());

        // ContainsKey
        assertTrue(map.containsKey("key1"));
        assertFalse(map.containsKey("key3"));

        // Clear
        map.clear();
        assertTrue(map.isEmpty());
    }

}

