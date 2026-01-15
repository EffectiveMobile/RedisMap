package org.redis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class RedisMapTest {

    private RedisMap map;
    private Jedis jedis;

    @BeforeEach
    void setUp() {
        map = new RedisMap();
        jedis = new Jedis("localhost", 6379);
        jedis.flushDB(); // чистим Redis перед каждым тестом
    }

    @AfterEach
    void tearDown() {
        jedis.flushDB();
        jedis.close();
    }

    @Test
    void size_shouldReturnCorrectSize() {
        assertEquals(0, map.size());

        map.put("a", "1");
        map.put("b", "2");

        assertEquals(2, map.size());
    }

    @Test
    void isEmpty_shouldWorkCorrectly() {
        assertTrue(map.isEmpty());

        map.put("key", "value");

        assertFalse(map.isEmpty());
    }

    @Test
    void containsKey_shouldReturnTrueIfKeyExists() {
        map.put("key", "value");

        assertTrue(map.containsKey("key"));
        assertFalse(map.containsKey("unknown"));
    }

    @Test
    void containsValue_shouldReturnTrueIfValueExists() {
        map.put("a", "1");
        map.put("b", "2");

        assertTrue(map.containsValue("1"));
        assertTrue(map.containsValue("2"));
        assertFalse(map.containsValue("3"));
    }

    @Test
    void get_shouldReturnValueByKey() {
        map.put("name", "Alex");

        assertEquals("Alex", map.get("name"));
        assertNull(map.get("unknown"));
    }

    @Test
    void put_shouldReturnOldValue() {
        assertNull(map.put("key", "value1"));

        String old = map.put("key", "value2");

        assertEquals("value1", old);
        assertEquals("value2", map.get("key"));
    }

    @Test
    void remove_shouldDeleteKey() {
        map.put("key", "value");

        String result = map.remove("key");

        assertEquals("value", result);
        assertFalse(map.containsKey("key"));
    }

    @Test
    void remove_shouldHandleMissingKey() {
        String result = map.remove("missing");

        assertNull( result);
    }

    @Test
    void putAll_shouldInsertAllEntries() {
        Map<String, String> data = new HashMap<>();
        data.put("a", "1");
        data.put("b", "2");

        map.putAll(data);

        assertEquals(2, map.size());
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
    }

    @Test
    void clear_shouldRemoveAllEntries() {
        map.put("a", "1");
        map.put("b", "2");

        map.clear();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());
    }

    @Test
    void keySet_shouldReturnAllKeys() {
        map.put("a", "1");
        map.put("b", "2");

        Set<String> keys = map.keySet();

        assertEquals(2, keys.size());
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("b"));
    }

    @Test
    void values_shouldReturnAllValues() {
        map.put("a", "1");
        map.put("b", "2");

        Collection<String> values = map.values();

        assertEquals(2, values.size());
        assertTrue(values.contains("1"));
        assertTrue(values.contains("2"));
    }

    @Test
    void entrySet_shouldReturnAllEntries() {
        map.put("a", "1");
        map.put("b", "2");

        Set<Map.Entry<String, String>> entries = map.entrySet();

        assertEquals(2, entries.size());

        Map<String, String> result = new HashMap<>();
        for (Map.Entry<String, String> entry : entries) {
            result.put(entry.getKey(), entry.getValue());
        }

        assertEquals("1", result.get("a"));
        assertEquals("2", result.get("b"));
    }



}
