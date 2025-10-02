package org.redis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса RedisMap
 */
class RedisMapTest {

    private RedisMap redisMap;
    private Jedis jedis;
    private static final String TEST_KEY = "test:redis:map";

    @BeforeEach
    void setUp() {
        // Очищаем тестовые данные перед каждым тестом
        jedis = new Jedis("localhost", 6379);
        jedis.del(TEST_KEY);
        redisMap = new RedisMap(TEST_KEY);
    }

    @AfterEach
    void tearDown() {
        // Очищаем тестовые данные после каждого теста
        jedis.del(TEST_KEY);
        jedis.close();
    }

    @Test
    void testConstructorWithValidKey() {
        // Проверяем создание объекта с валидным ключом
        RedisMap map = new RedisMap("valid:key");
        assertNotNull(map);
    }

    @Test
    void testSize() {
        // Тестируем метод size()
        assertEquals(0, redisMap.size());

        redisMap.put("key1", "value1");
        assertEquals(1, redisMap.size());

        redisMap.put("key2", "value2");
        assertEquals(2, redisMap.size());

        redisMap.remove("key1");
        assertEquals(1, redisMap.size());
    }

    @Test
    void testIsEmpty() {
        // Тестируем метод isEmpty()
        assertTrue(redisMap.isEmpty());

        redisMap.put("key1", "value1");
        assertFalse(redisMap.isEmpty());

        redisMap.remove("key1");
        assertTrue(redisMap.isEmpty());
    }

    @Test
    void testContainsKey() {
        // Тестируем метод containsKey()
        redisMap.put("existingKey", "value");

        assertTrue(redisMap.containsKey("existingKey"));
        assertFalse(redisMap.containsKey("nonExistingKey"));
        assertFalse(redisMap.containsKey(123)); // Не строковый ключ
    }

    @Test
    void testContainsValue() {
        // Тестируем метод containsValue()
        redisMap.put("key1", "testValue");
        redisMap.put("key2", "anotherValue");

        assertTrue(redisMap.containsValue("testValue"));
        assertTrue(redisMap.containsValue("anotherValue"));
        assertFalse(redisMap.containsValue("nonExistingValue"));
        assertFalse(redisMap.containsValue(123)); // Не строковое значение
    }

    @Test
    void testGet() {
        // Тестируем метод get()
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertEquals("value1", redisMap.get("key1"));
        assertEquals("value2", redisMap.get("key2"));
        assertNull(redisMap.get("nonExistingKey"));
        assertNull(redisMap.get(123)); // Не строковый ключ
    }

    @Test
    void testPut() {
        // Тестируем метод put() для нового ключа
        String result1 = redisMap.put("newKey", "newValue");
        assertNull(result1);
        assertEquals("newValue", redisMap.get("newKey"));

        // Тестируем обновление существующего ключа
        redisMap.put("existingKey", "oldValue");
        String result2 = redisMap.put("existingKey", "updatedValue");
        assertEquals("oldValue", result2);
        assertEquals("updatedValue", redisMap.get("existingKey"));
    }

    @Test
    void testRemove() {
        // Тестируем метод remove()
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        // Удаление существующего ключа
        String result1 = redisMap.remove("key1");
        assertEquals("", result1);
        assertFalse(redisMap.containsKey("key1"));
        assertEquals(1, redisMap.size());

        // Удаление несуществующего ключа
        String result2 = redisMap.remove("nonExistingKey");
        assertNull(result2);
    }

    @Test
    void testPutAll() {
        // Тестируем метод putAll()
        Map<String, String> sourceMap = new HashMap<>();
        sourceMap.put("key1", "value1");
        sourceMap.put("key2", "value2");
        sourceMap.put("key3", "value3");

        redisMap.putAll(sourceMap);

        assertEquals(3, redisMap.size());
        assertEquals("value1", redisMap.get("key1"));
        assertEquals("value2", redisMap.get("key2"));
        assertEquals("value3", redisMap.get("key3"));
    }

    @Test
    void testClear() {
        // Тестируем метод clear()
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertEquals(2, redisMap.size());

        redisMap.clear();

        assertEquals(0, redisMap.size());
        assertTrue(redisMap.isEmpty());
    }

    @Test
    void testKeySet() {
        // Тестируем метод keySet()
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<String> keys = redisMap.keySet();

        assertEquals(2, keys.size());
        assertTrue(keys.contains("key1"));
        assertTrue(keys.contains("key2"));

        // Тестируем пустой набор ключей
        redisMap.clear();
        Set<String> emptyKeys = redisMap.keySet();
        assertTrue(emptyKeys.isEmpty());
    }

    @Test
    void testValues() {
        // Тестируем метод values()
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        java.util.Collection<String> values = redisMap.values();

        assertEquals(2, values.size());
        assertTrue(values.contains("value1"));
        assertTrue(values.contains("value2"));

        // Тестируем пустую коллекцию значений
        redisMap.clear();
        java.util.Collection<String> emptyValues = redisMap.values();
        assertTrue(emptyValues.isEmpty());
    }

    @Test
    void testEntrySet() {
        // Тестируем метод entrySet()
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();

        assertEquals(2, entries.size());

        // Проверяем, что все записи присутствуют
        boolean foundKey1 = false;
        boolean foundKey2 = false;

        for (Map.Entry<String, String> entry : entries) {
            if ("key1".equals(entry.getKey()) && "value1".equals(entry.getValue())) {
                foundKey1 = true;
            }
            if ("key2".equals(entry.getKey()) && "value2".equals(entry.getValue())) {
                foundKey2 = true;
            }
        }

        assertTrue(foundKey1);
        assertTrue(foundKey2);

        // Тестируем пустой набор записей
        redisMap.clear();
        Set<Map.Entry<String, String>> emptyEntries = redisMap.entrySet();
        assertTrue(emptyEntries.isEmpty());
    }

    @Test
    void testMultipleInstancesSameKey() {
        // Тестируем работу нескольких экземпляров с одним ключом
        RedisMap map1 = new RedisMap(TEST_KEY);
        RedisMap map2 = new RedisMap(TEST_KEY);

        map1.put("sharedKey", "valueFromMap1");
        assertEquals("valueFromMap1", map2.get("sharedKey"));

        map2.put("sharedKey", "valueFromMap2");
        assertEquals("valueFromMap2", map1.get("sharedKey"));
    }

    @Test
    void testSpecialCharacters() {
        // Тестируем работу со специальными символами
        String keyWithSpecials = "key with spaces";
        String valueWithSpecials = "value with \n newline and \t tab";

        redisMap.put(keyWithSpecials, valueWithSpecials);
        assertEquals(valueWithSpecials, redisMap.get(keyWithSpecials));
    }

    @Test
    void testNullAndEmptyValues() {
        // Тестируем работу с пустыми значениями
        redisMap.put("emptyKey", "");
        redisMap.put("spaceKey", " ");

        assertEquals("", redisMap.get("emptyKey"));
        assertEquals(" ", redisMap.get("spaceKey"));
    }
}
