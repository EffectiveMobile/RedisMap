package org.redis;

import org.junit.jupiter.api.*;
import redis.clients.jedis.Jedis;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Простые тесты RedisMap для учебных целей.
 * Требует запущенный Redis на localhost:6379
 */
class RedisMapTest {

    private static Jedis jedis;
    private RedisMap redisMap;
    private static final String TEST_NAMESPACE = "test:simple";

    @BeforeAll
    static void setUp() {
        try {
            jedis = new Jedis("localhost", 6379);
            jedis.ping();
            System.out.println(" Redis подключен успешно");
        } catch (Exception e) {
            System.out.println(" Redis недоступен: " + e.getMessage());
            System.out.println("Запустите Redis: docker-compose up -d");
            Assumptions.assumeTrue(false, "Redis недоступен");
        }
    }

    @AfterAll
    static void tearDown() {
        if (jedis != null) {
            jedis.close();
        }
    }

    @BeforeEach
    void setUpEach() {
        redisMap = new RedisMap(jedis, TEST_NAMESPACE);
        jedis.del(TEST_NAMESPACE);
    }

    @AfterEach
    void tearDownEach() {
        jedis.del(TEST_NAMESPACE);
    }

    @Test
    @DisplayName("Тест 1: Базовые операции Map")
    void testBasicOperations() {
        assertTrue(redisMap.isEmpty());
        assertEquals(0, redisMap.size());

        assertNull(redisMap.put("key1", "value1"));
        assertNull(redisMap.put("key2", "value2"));

        assertEquals(2, redisMap.size());
        assertFalse(redisMap.isEmpty());

        assertEquals("value1", redisMap.get("key1"));
        assertEquals("value2", redisMap.get("key2"));

        assertTrue(redisMap.containsKey("key1"));
        assertFalse(redisMap.containsKey("nonexistent"));

        assertEquals("value1", redisMap.put("key1", "newValue1"));
        assertEquals("newValue1", redisMap.get("key1"));

        assertEquals("newValue1", redisMap.remove("key1"));
        assertFalse(redisMap.containsKey("key1"));
        assertEquals(1, redisMap.size());

        redisMap.clear();
        assertTrue(redisMap.isEmpty());
        assertEquals(0, redisMap.size());
    }

    @Test
    @DisplayName("Тест 2: Методы коллекций")
    void testCollectionMethods() {
        redisMap.put("a", "1");
        redisMap.put("b", "2");
        redisMap.put("c", "3");

        Set<String> keys = redisMap.keySet();
        assertEquals(3, keys.size());
        assertTrue(keys.contains("a"));
        assertTrue(keys.contains("b"));
        assertTrue(keys.contains("c"));

        Collection<String> values = redisMap.values();
        assertEquals(3, values.size());
        assertTrue(values.contains("1"));
        assertTrue(values.contains("2"));
        assertTrue(values.contains("3"));

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();
        assertEquals(3, entries.size());
        
        boolean foundA = false, foundB = false, foundC = false;
        for (Map.Entry<String, String> entry : entries) {
            if ("a".equals(entry.getKey()) && "1".equals(entry.getValue())) foundA = true;
            if ("b".equals(entry.getKey()) && "2".equals(entry.getValue())) foundB = true;
            if ("c".equals(entry.getKey()) && "3".equals(entry.getValue())) foundC = true;
        }
        assertTrue(foundA && foundB && foundC);
    }

    @Test
    @DisplayName("Тест 3: putAll операция")
    void testPutAll() {
        Map<String, String> data = new HashMap<>();
        data.put("x", "10");
        data.put("y", "20");
        data.put("z", "30");

        redisMap.putAll(data);

        assertEquals(3, redisMap.size());
        assertEquals("10", redisMap.get("x"));
        assertEquals("20", redisMap.get("y"));
        assertEquals("30", redisMap.get("z"));
    }

    @Test
    @DisplayName("Тест 4: Обработка null и неверных типов")
    void testEdgeCases() {
        assertFalse(redisMap.containsKey(null));
        assertNull(redisMap.get(null));
        assertNull(redisMap.remove(null));

        assertFalse(redisMap.containsKey(123));
        assertNull(redisMap.get(123));
        assertNull(redisMap.remove(123));
        
        redisMap.put("emptyKey", "");
        assertTrue(redisMap.containsKey("emptyKey"));
        assertEquals("", redisMap.get("emptyKey"));
    }

    @Test
    @DisplayName("Тест 5: Изоляция namespace")
    void testNamespaceIsolation() {
        RedisMap map1 = new RedisMap(jedis, "namespace1");
        RedisMap map2 = new RedisMap(jedis, "namespace2");

        map1.put("key", "value1");
        map2.put("key", "value2");

        assertEquals("value1", map1.get("key"));
        assertEquals("value2", map2.get("key"));
        assertEquals(1, map1.size());
        assertEquals(1, map2.size());

        jedis.del("namespace1");
        jedis.del("namespace2");
    }
}
