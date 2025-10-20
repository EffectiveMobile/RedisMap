package org.redis.implementation;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * @author Sidorin Aleksei
 * @version 1.0
 * @since 17.10.2025
 */

class RedisMapTest {

    private JedisPool jedisPool;
    private RedisMap redisMap;
    private static final String TEST_REDIS_KEY = "test:redis:map";

    @BeforeEach
    void setUp() {
        jedisPool = new JedisPool(new JedisPoolConfig(), "localhost", 6379);
        redisMap = new RedisMap(jedisPool, TEST_REDIS_KEY);

        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del(TEST_REDIS_KEY);
        }
    }

    @AfterEach
    void tearDown() {
        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del(TEST_REDIS_KEY);
        }

        if (jedisPool != null) {
            jedisPool.close();
        }
    }

    @Test
    @DisplayName("Конструктор должен выбрасывать исключение при null параметрах")
    void constructor_ShouldThrowException_WhenNullParameters() {
        assertThrows(NullPointerException.class, () -> new RedisMap(null, "test"));
        assertThrows(NullPointerException.class, () -> new RedisMap(jedisPool, null));
    }

    @Test
    @DisplayName("Метод size() должен возвращать правильный размер")
    void size_ShouldReturnCorrectSize() {
        assertEquals(0, redisMap.size());

        redisMap.put("key1", "value1");
        assertEquals(1, redisMap.size());

        redisMap.put("key2", "value2");
        assertEquals(2, redisMap.size());

        redisMap.remove("key1");
        assertEquals(1, redisMap.size());
    }

    @Test
    @DisplayName("Метод isEmpty() должен правильно определять пустоту")
    void isEmpty_ShouldWorkCorrectly() {
        assertTrue(redisMap.isEmpty());

        redisMap.put("key1", "value1");
        assertFalse(redisMap.isEmpty());

        redisMap.remove("key1");
        assertTrue(redisMap.isEmpty());
    }

    @Test
    @DisplayName("Метод containsKey() должен правильно проверять наличие ключа")
    void containsKey_ShouldCheckKeyExistence() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertTrue(redisMap.containsKey("key1"));
        assertTrue(redisMap.containsKey("key2"));
        assertFalse(redisMap.containsKey("nonexistent"));
    }

    @Test
    @DisplayName("Метод containsKey() должен выбрасывать исключение при null ключе")
    void containsKey_ShouldThrowException_WhenKeyIsNull() {
        assertThrows(IllegalArgumentException.class, () -> redisMap.containsKey(null));
    }

    @Test
    @DisplayName("Метод containsValue() должен правильно проверять наличие значения")
    void containsValue_ShouldCheckValueExistence() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        redisMap.put("key3", "duplicate");
        redisMap.put("key4", "duplicate");

        assertTrue(redisMap.containsValue("value1"));
        assertTrue(redisMap.containsValue("value2"));
        assertTrue(redisMap.containsValue("duplicate"));
        assertFalse(redisMap.containsValue("nonexistent"));
    }

    @Test
    @DisplayName("Метод containsValue() должен выбрасывать исключение при null значении")
    void containsValue_ShouldThrowException_WhenValueIsNull() {
        assertThrows(IllegalArgumentException.class, () -> redisMap.containsValue(null));
    }

    @Test
    @DisplayName("Метод get() должен возвращать правильные значения")
    void get_ShouldReturnCorrectValues() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertEquals("value1", redisMap.get("key1"));
        assertEquals("value2", redisMap.get("key2"));
        assertNull(redisMap.get("nonexistent"));
    }

    @Test
    @DisplayName("Метод get() должен выбрасывать исключение при null ключе")
    void get_ShouldThrowException_WhenKeyIsNull() {
        assertThrows(IllegalArgumentException.class, () -> redisMap.get(null));
    }

    @Test
    @DisplayName("Метод put() должен добавлять и обновлять значения")
    void put_ShouldAddAndUpdateValues() {
        String result1 = redisMap.put("key1", "value1");
        assertEquals("value1", result1);
        assertEquals("value1", redisMap.get("key1"));

        String result2 = redisMap.put("key1", "newvalue");
        assertEquals("newvalue", result2);
        assertEquals("newvalue", redisMap.get("key1"));
    }

    @Test
    @DisplayName("Метод put() должен выбрасывать исключение при null параметрах")
    void put_ShouldThrowException_WhenParametersAreNull() {
        assertThrows(IllegalArgumentException.class, () -> redisMap.put(null, "value"));
        assertThrows(IllegalArgumentException.class, () -> redisMap.put("key", null));
        assertThrows(IllegalArgumentException.class, () -> redisMap.put(null, null));
    }

    @Test
    @DisplayName("Метод remove() должен удалять элементы")
    void remove_ShouldRemoveElements() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        String removed = redisMap.remove("key1");
        assertEquals(null, removed);
        assertFalse(redisMap.containsKey("key1"));
        assertTrue(redisMap.containsKey("key2"));

        String nonExistent = redisMap.remove("nonexistent");
        assertNull(nonExistent);
    }

    @Test
    @DisplayName("Метод remove() должен выбрасывать исключение при null ключе")
    void remove_ShouldThrowException_WhenKeyIsNull() {
        assertThrows(IllegalArgumentException.class, () -> redisMap.remove(null));
    }

    @Test
    @DisplayName("Метод putAll() должен добавлять все элементы из другой мапы")
    void putAll_ShouldAddAllElements() {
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
    @DisplayName("Метод putAll() должен выбрасывать исключение при null или пустой мапе")
    void putAll_ShouldThrowException_WhenMapIsNullOrEmpty() {
        assertThrows(IllegalArgumentException.class, () -> redisMap.putAll(null));
        assertThrows(IllegalArgumentException.class, () -> redisMap.putAll(new HashMap<>()));
    }

    @Test
    @DisplayName("Метод putAll() должен выбрасывать исключение при null ключах или значениях")
    void putAll_ShouldThrowException_WhenMapContainsNull() {
        Map<String, String> invalidMap = new HashMap<>();
        invalidMap.put(null, "value");

        assertThrows(IllegalArgumentException.class, () -> redisMap.putAll(invalidMap));

        invalidMap.clear();
        invalidMap.put("key", null);

        assertThrows(IllegalArgumentException.class, () -> redisMap.putAll(invalidMap));
    }

    @Test
    @DisplayName("Метод clear() должен очищать все элементы")
    void clear_ShouldRemoveAllElements() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertEquals(2, redisMap.size());

        redisMap.clear();

        assertEquals(0, redisMap.size());
        assertTrue(redisMap.isEmpty());
    }

    @Test
    @DisplayName("Метод keySet() должен возвращать все ключи")
    void keySet_ShouldReturnAllKeys() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        redisMap.put("key3", "value3");

        Set<String> keys = redisMap.keySet();

        assertEquals(3, keys.size());
        assertTrue(keys.contains("key1"));
        assertTrue(keys.contains("key2"));
        assertTrue(keys.contains("key3"));
    }

    @Test
    @DisplayName("Метод values() должен возвращать все значения")
    void values_ShouldReturnAllValues() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        redisMap.put("key3", "value3");

        Collection<String> values = redisMap.values();

        assertEquals(3, values.size());
        assertTrue(values.contains("value1"));
        assertTrue(values.contains("value2"));
        assertTrue(values.contains("value3"));
    }

    @Test
    @DisplayName("Метод entrySet() должен возвращать все записи")
    void entrySet_ShouldReturnAllEntries() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();

        assertEquals(2, entries.size());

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
    }

    @Test
    @DisplayName("Изолированность разных экземпляров RedisMap")
    void differentInstances_ShouldBeIsolated() {
        RedisMap map1 = new RedisMap(jedisPool, "map1");
        RedisMap map2 = new RedisMap(jedisPool, "map2");

        map1.put("key", "value1");
        map2.put("key", "value2");

        assertEquals("value1", map1.get("key"));
        assertEquals("value2", map2.get("key"));

        try (Jedis jedis = jedisPool.getResource()) {
            jedis.del("map1", "map2");
        }
    }
}