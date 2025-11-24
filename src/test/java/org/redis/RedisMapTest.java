package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redis.map.RedisMap;
import org.redis.serializer.StringSerializer;
import redis.clients.jedis.JedisPool;

import java.util.AbstractMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class RedisMapTest {

    private JedisPool pool;
    private RedisMap<String, String> map;

    @BeforeEach
    void setUp() {
        pool = new JedisPool("localhost", 6379);
        map = new RedisMap<>(
                pool,
                "test-map",
                new StringSerializer(),
                new StringSerializer(),
                String.class,
                String.class
        );
        map.clear();
        map.put("a", "1");
        map.put("b", "2");
    }

    @Test
    void testSize() {
        assertEquals(2, map.size());
        assertFalse(map.isEmpty());
    }

    @Test
    void testPutAndGet() {
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
        assertEquals("1", map.put("a", "X"));
        assertEquals("X", map.get("a"));
    }

    @Test
    void testRemove() {
        assertEquals("1", map.remove("a"));
        assertNull(map.get("a"));
        assertNull(map.remove("c"));
    }

    @Test
    void testContainsKey() {
        assertTrue(map.containsKey("a"));
        assertFalse(map.containsKey("c"));
        assertFalse(map.containsKey("123"));
    }

    @Test
    void testContainsValue() {
        assertTrue(map.containsValue("1"));
        assertTrue(map.containsValue("2"));
        assertFalse(map.containsValue("3"));
        assertFalse(map.containsValue("123"));
    }

    @Test
    void testPutAll() {
        Map<String, String> bulk = Map.of("x", "10", "y", "20");
        map.putAll(bulk);
        assertEquals(4, map.size());
        assertEquals("20", map.get("y"));
    }

    @Test
    void testClear() {
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void testKeySet() {
        assertEquals(Set.of("a", "b"), map.keySet());
    }

    @Test
    void testValues() {
        assertTrue(map.values().containsAll(List.of("1", "2")));
    }

    @Test
    void testEntrySet() {
        assertTrue(map.entrySet().contains(new AbstractMap.SimpleEntry<>("a", "1")));
        assertEquals(2, map.entrySet().size());
    }
}
