package org.redis;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.JedisPool;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Тесты для RedisMap с изоляцией через уникальный hashKey на тест.
 */
class RedisMapTest {

    private static JedisPool pool;

    private RedisMap map;

    /**
     * Инициализация пула соединений к локальному Redis.
     */
    @BeforeAll
    static void initPool() {
        pool = new JedisPool("localhost", 6379);
    }

    /**
     * Перед каждым тестом создаётся уникальный хеш для изоляции.
     */
    @BeforeEach
    void setUp() {
        String hashKey = "redis-map-test:" + UUID.randomUUID();
        map = new RedisMap(pool, hashKey);
    }

    /**
     * Закрытие пула после всех тестов.
     */
    @AfterAll
    static void closePool() {
        if (pool != null) {
            pool.close();
        }
    }

    /**
     * Проверяет size и isEmpty.
     */
    @Test
    void testIsEmptyAndSize() {
        assertTrue(map.isEmpty());
        assertEquals(0, map.size());

        map.put("key1", "value1");
        map.put("key2", "value2");
        map.put("key3", "value3");

        assertFalse(map.isEmpty());
        assertEquals(3, map.size());
    }

    /**
     * Проверяет put/get и возврат предыдущего значения при перезаписи.
     */
    @Test
    void testPutGetOverwriteReturnsPrev() {
        assertNull(map.put("key", "value"));
        assertEquals("value", map.get("key"));

        assertEquals("value", map.put("key", "new"));
        assertEquals("new", map.get("key"));
    }

    /**
     * Проверяет remove и возврат предыдущего значения.
     */
    @Test
    void testRemoveReturnsPrev() {
        map.put("remove", "text");
        assertEquals("text", map.remove("remove"));
        assertNull(map.remove("remove"));
    }

    /**
     * Проверяет putAll и clear.
     */
    @Test
    void testPutAllAndClear() {
        Map<String, String> initial = new HashMap<>();
        initial.put("a", "alpha");
        initial.put("b", "beta");

        map.putAll(initial);
        assertEquals(2, map.size());
        assertEquals("alpha", map.get("a"));
        assertEquals("beta", map.get("b"));

        map.clear();
        assertTrue(map.isEmpty());
    }

    /**
     * Проверяет containsKey и containsValue.
     */
    @Test
    void testContainsKeyAndContainsValue() {
        map.put("город", "Астрахань");
        map.put("страна", "Россия");

        assertTrue(map.containsKey("город"));
        assertFalse(map.containsKey("улица"));

        assertTrue(map.containsValue("Россия"));
        assertFalse(map.containsValue("Казахстан"));
    }

    /**
     * Проверяет снимки keySet/values/entrySet и их немодифицируемость.
     */
    @Test
    void testKeySetValuesEntrySetSnapshotsAndUnmodifiable() {
        map.put("x", "икс");
        map.put("y", "игрек");

        Set<String> keys = map.keySet();
        assertEquals(new HashSet<>(Arrays.asList("x", "y")), keys);

        Collection<String> values = map.values();
        assertTrue(values.contains("икс"));
        assertTrue(values.contains("игрек"));
        assertEquals(2, values.size());

        Set<Map.Entry<String, String>> entries = map.entrySet();
        Map<String, String> expected = new HashMap<>();
        expected.put("x", "икс");
        expected.put("y", "игрек");
        assertEquals(expected.entrySet(), entries);

        // Проверка немодифицируемости
        assertThrows(UnsupportedOperationException.class, () -> keys.add("z"));
        assertThrows(UnsupportedOperationException.class, () -> values.add("зет"));
        assertThrows(UnsupportedOperationException.class, entries::clear);
    }

    /**
     * Проверяет equals и hashCode при сравнении с обычной картой.
     */
    @Test
    void testEqualsAndHashCodeWithHashMap() {
        map.put("a", "1");
        map.put("b", "2");

        Map<String, String> regular = new HashMap<>();
        regular.put("a", "1");
        regular.put("b", "2");

        assertEquals(map, regular);
        assertEquals(regular, map);
        assertEquals(regular.hashCode(), map.hashCode());
    }

    /**
     * Проверяет, что null ключи/значения не поддерживаются.
     */
    @Test
    void testNullKeyValueNotAllowed() {
        assertThrows(NullPointerException.class, () -> map.put(null, "value"));
        assertThrows(NullPointerException.class, () -> map.put("key", null));
        assertThrows(NullPointerException.class, () -> map.containsKey(null));
        assertThrows(NullPointerException.class, () -> map.containsValue(null));
        assertThrows(NullPointerException.class, () -> map.get(null));
        assertThrows(NullPointerException.class, () -> map.remove(null));
    }
}
