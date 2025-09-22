package org.redis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class RedisMapTest {

    private static Jedis jedis;
    private static Map<String, String> redisMap;

    @BeforeAll
    static void setup() {
        jedis = new Jedis("localhost", 6379);
        redisMap = new RedisMap(jedis);
        redisMap.clear();
    }

    @AfterEach
    void cleanup() {
        redisMap.clear();
    }

    @Test
    void testPutAndGet() {
        redisMap.put("key1", "value1");
        assertEquals("value1", redisMap.get("key1"));
    }

    @Test
    void testRemove() {
        redisMap.put("key1", "value1");
        assertEquals("value1", redisMap.remove("key1"));
        assertNull(redisMap.get("key1"));
    }

    @Test
    void testContainsKeyAndValue() {
        redisMap.put("key1", "value1");
        assertTrue(redisMap.containsKey("key1"));
        assertTrue(redisMap.containsValue("value1"));
    }

    @Test
    void testSizeAndClear() {
        redisMap.put("a", "1");
        redisMap.put("b", "2");
        assertEquals(2, redisMap.size());
        redisMap.clear();
        assertTrue(redisMap.isEmpty());
    }
}