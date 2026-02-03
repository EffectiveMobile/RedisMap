package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class RedisMapTest {

    private JedisPool pool;
    private RedisMap map;

    @BeforeEach
    public void beforeEach() {
        pool = new JedisPool(new JedisPoolConfig(), "localhost", 6379);
        String MAP_NAME = "testMap";
        map = new RedisMap(pool, MAP_NAME);
        map.clear();
    }

    private void closePool() {
        if (pool != null) {
            pool.close();
        }
    }

    @Test
    public void testPutAndGet() {
        assertNull(map.put("a", "1"));
        assertEquals("1", map.get("a"));
        assertEquals(1, map.size());
        assertTrue(map.containsKey("a"));
        assertTrue(map.containsValue("1"));

        closePool();
    }

    @Test
    public void testRemove() {
        map.put("k", "v");

        assertEquals("v", map.remove("k"));
        assertNull(map.get("k"));
        assertFalse(map.containsKey("k"));

        closePool();
    }

    @Test
    public void testPutAllAndSize() {
        Map<String, String> m = new HashMap<>();
        m.put("x", "10");
        m.put("y", "20");

        map.putAll(m);

        assertEquals(2, map.size());
        assertEquals("10", map.get("x"));
        assertEquals("20", map.get("y"));

        closePool();
    }

    @Test
    public void testClearAndIsEmpty() {
        map.put("one", "1");
        map.clear();

        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        closePool();
    }

    @Test
    public void testKeySetValuesEntrySet() {
        map.put("k1", "v1");
        map.put("k2", "v2");

        Set<String> keys = map.keySet();

        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), keys);
        Collection<String> values = map.values();
        assertTrue(values.containsAll(Arrays.asList("v1", "v2")));
        assertEquals(2, values.size());
        Set<Map.Entry<String, String>> entries = map.entrySet();
        Map<String, String> snapshot = new HashMap<>();
        for (Map.Entry<String, String> e : entries) {
            snapshot.put(e.getKey(), e.getValue());
        }
        assertEquals(2, snapshot.size());
        assertEquals("v1", snapshot.get("k1"));

        closePool();
    }

    @Test
    public void testOverwritePutReturnsPrevious() {
        map.put("a", "1");

        assertEquals("1", map.put("a", "2"));
        assertEquals("2", map.get("a"));

        closePool();
    }

}