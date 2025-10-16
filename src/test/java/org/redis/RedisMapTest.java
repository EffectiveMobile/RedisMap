package org.redis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.JedisPool;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RedisMapTest {
    private JedisPool pool;
    private RedisMap map;
    private final String KEY = "test-map";

    @BeforeEach
    void setup() {
        pool = new JedisPool("localhost", 6379);
        map = new RedisMap(pool, KEY);
        map.clear();
    }

    @AfterEach
    void teardown() {
        map.clear();
        map.close();
    }

    @Test
    void testPutGetSizeIsEmpty() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        assertNull(map.put("a", "1"));
        assertEquals("1", map.get("a"));
        assertFalse(map.isEmpty());
        assertEquals(1, map.size());

        assertEquals("1", map.put("a", "2"));
        assertEquals("2", map.get("a"));
        assertEquals(1, map.size());
    }

    @Test
    void testContainsKeyAndValue() {
        map.put("k1", "v1");
        map.put("k2", "v2");
        assertTrue(map.containsKey("k1"));
        assertTrue(map.containsValue("v2"));
        assertFalse(map.containsKey("no"));
    }

    @Test
    void testRemove() {
        map.put("x", "y");
        assertEquals("y", map.remove("x"));
        assertNull(map.get("x"));
        assertFalse(map.containsKey("x"));
        assertFalse(map.containsValue("y"));
    }

    @Test
    void testPutAllAndClear() {
        Map<String, String> src = new HashMap<>();
        src.put("a", "1");
        src.put("b", "2");
        map.putAll(src);
        assertEquals(2, map.size());
        map.clear();
        assertTrue(map.isEmpty());
    }

    @Test
    void testKeySetValuesEntrySet() {
        map.put("k1", "v1");
        map.put("k2", "v2");

        Set<String> keys = map.keySet();
        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), keys);

        Collection<String> vals = map.values();
        assertTrue(vals.containsAll(Arrays.asList("v1", "v2")));

        Set<Map.Entry<String, String>> entries = map.entrySet();
        assertEquals(2, entries.size());
    }

    @Test
    void testEqualsHashCode() {
        map.put("a", "1");
        map.put("b", "2");

        Map<String, String> other = new HashMap<>();
        other.put("a", "1");
        other.put("b", "2");

        assertEquals(other, map);
        assertEquals(other.hashCode(), map.hashCode());
    }

    @Test
    void testNullKeyOrValueThrows() {
        assertThrows(NullPointerException.class, () -> map.put(null, "v"));
        assertThrows(NullPointerException.class, () -> map.put("k", null));
        Map<String, String> m = new HashMap<>();
        m.put("k1", null);
        assertThrows(NullPointerException.class, () -> map.putAll(m));
    }

}
