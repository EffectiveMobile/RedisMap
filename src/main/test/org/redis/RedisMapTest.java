package org.redis;

import org.junit.jupiter.api.*;
import org.redis.service.RedisMap;

import static org.junit.jupiter.api.Assertions.*;

import java.util.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class RedisMapTest {

    private RedisMap map;

    @BeforeEach
    void setup() {
        map = new RedisMap("testmap");
        map.clear();
    }

    @Test
    void testPutAndGet() {
        assertNull(map.put("key1", "value1"));
        assertEquals("value1", map.get("key1"));
        assertEquals("value1", map.put("key1", "value2"));
        assertEquals("value2", map.get("key1"));
    }

    @Test
    void testSizeAndIsEmpty() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("k1", "v1");
        map.put("k2", "v2");

        assertFalse(map.isEmpty());
        assertEquals(2, map.size());
    }

    @Test
    void testContainsKeyAndContainsValue() {
        map.put("k1", "v1");
        assertTrue(map.containsKey("k1"));
        assertFalse(map.containsKey("k2"));

        assertTrue(map.containsValue("v1"));
        assertFalse(map.containsValue("v2"));
    }

    @Test
    void testRemove() {
        map.put("key", "val");
        assertEquals("val", map.remove("key"));
        assertNull(map.get("key"));
        assertFalse(map.containsKey("key"));
        assertNull(map.remove("key"));
    }

    @Test
    void testPutAll() {
        Map<String, String> bulk = new HashMap<>();
        bulk.put("a", "1");
        bulk.put("b", "2");
        map.putAll(bulk);

        assertEquals(2, map.size());
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
    }

    @Test
    void testClear() {
        map.put("x", "xval");
        map.put("y", "yval");
        map.clear();
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void testKeySetValuesEntrySet() {
        map.put("k1", "v1");
        map.put("k2", "v2");

        Set<String> keys = map.keySet();
        assertEquals(2, keys.size());
        assertTrue(keys.contains("k1"));
        assertTrue(keys.contains("k2"));

        Collection<String> values = map.values();
        assertTrue(values.contains("v1"));
        assertTrue(values.contains("v2"));

        Set<Map.Entry<String, String>> entries = map.entrySet();
        Map<String, String> entriesMap = new HashMap<>();
        for (Map.Entry<String, String> e : entries) {
            entriesMap.put(e.getKey(), e.getValue());
        }
        assertEquals(2, entriesMap.size());
        assertEquals("v1", entriesMap.get("k1"));
        assertEquals("v2", entriesMap.get("k2"));
    }
}
