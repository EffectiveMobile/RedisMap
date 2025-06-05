package org.redis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class RedisMapTest {

    private static final String TEST_PREFIX = "test:";
    private final JedisPoolConfig config = new JedisPoolConfig();
    private final JedisPool jedisPool = new JedisPool(config, "localhost", 6379);
    private final Map<String, String> redisMap = new RedisMap(jedisPool, TEST_PREFIX);

    @AfterEach
    void tearDown() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(TEST_PREFIX + "*");
            if (!keys.isEmpty()) {
                jedis.del(keys.toArray(new String[0]));
            }
        }
    }

    @Test
    void size_ShouldReturnZero_WhenEmpty() {
        assertEquals(0, redisMap.size());
    }

    @Test
    void size_ShouldReturnCorrectSize_WhenNotEmpty() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertEquals(2, redisMap.size());
    }

    @Test
    void isEmpty_WhenEmpty_ShouldReturnTrue() {
        assertTrue(redisMap.isEmpty());
    }

    @Test
    void isEmpty_WithElements_ShouldReturnFalse() {
        redisMap.put("key1", "value1");

        assertFalse(redisMap.isEmpty());
    }

    @Test
    void containsKey_ShouldReturnTrue_WhenKeyExists() {
        redisMap.put("existingKey", "value");

        assertTrue(redisMap.containsKey("existingKey"));
    }

    @Test
    void containsKey_ShouldReturnFalse_WhenKeyNotExists() {
        redisMap.put("existingKey", "value");

        assertFalse(redisMap.containsKey("notExistingKey"));
    }

    @Test
    void containsKey_ShouldReturnFalse_WhenNonStringValue() {
        redisMap.put("key", "value");

        assertFalse(redisMap.containsKey(2));
    }

    @Test
    void containsValue_ShouldReturnTrue_WhenValueExists() {
        redisMap.put("key1", "existingValue");

        assertTrue(redisMap.containsValue("existingValue"));
    }

    @Test
    void containsValue_ShouldReturnFalse_WhenValueNotExists() {
        redisMap.put("key1", "existingValue");

        assertFalse(redisMap.containsValue("notExistingValue"));
    }

    @Test
    void containsValue_ShouldReturnFalse_WhenNonStringValue() {
        redisMap.put("key1", "value1");

        assertFalse(redisMap.containsValue(1));
    }

    @Test
    void get_ShouldReturnValue_WhenKeyExists() {
        redisMap.put("key1", "value1");

        assertEquals("value1", redisMap.get("key1"));
    }

    @Test
    void get_ShouldReturnNull_WhenKeyNotExists() {
        redisMap.put("key1", "value1");

        assertNull(redisMap.get("nonExistingKey"));
    }

    @Test
    void get_WithNonStringKey_ShouldReturnNull() {
        redisMap.put("key1", "value1");

        assertNull(redisMap.get(123));
    }

    @Test
    void put_ShouldReturnNull_WhenNewKey() {
        assertNull(redisMap.put("key1", "value1"));
    }

    @Test
    void put_ShouldReturnOldValue_WhenExistingKey() {
        String expectedResult = "value1";
        redisMap.put("key1", expectedResult);

        String result = redisMap.put("key1", "newValue");

        assertEquals(expectedResult, result);
    }

    @Test
    void put_ShouldSaveValue() {
        redisMap.put("key1", "value1");

        assertEquals("value1", redisMap.get("key1"));
    }

    @Test
    void remove_ShouldReturnValue_WhenKeyExists() {
        String expectedResult = "value1";
        redisMap.put("key1", expectedResult);

        String result = redisMap.remove("key1");

        assertEquals(expectedResult, result);
    }

    @Test
    void remove_ShouldReturnNull_WhenKeyNotExists() {
        redisMap.put("key1", "value1");

        assertNull(redisMap.remove("notExistingKey"));
    }

    @Test
    void remove_ShouldReturnNull_WhenNonStringKey() {
        redisMap.put("key1", "value1");

        assertNull(redisMap.remove(1));
    }

    @Test
    void remove_ShouldDeleteKey_WhenKeyExists() {
        redisMap.put("key1", "value1");
        redisMap.remove("key1");

        assertFalse(redisMap.containsKey("key1"));
    }

    @Test
    void putAll_ShouldAddEntries_WhenValidMap() {
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", "value2");

        redisMap.putAll(map);

        assertEquals(2, redisMap.size());
    }

    @Test
    void clear_ShouldRemoveAllEntries() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        redisMap.clear();

        assertEquals(0, redisMap.size());
    }

    @Test
    void keySet_ShouldReturnAllKeys_WhenEntriesExist() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<String> keys = redisMap.keySet();

        assertEquals(2, keys.size());
        assertTrue(keys.contains("key1"));
        assertTrue(keys.contains("key2"));
    }

    @Test
    void keySet_ShouldReturnEmptySet_WhenEntriesNotExist() {
        Set<String> keys = redisMap.keySet();

        assertTrue(keys.isEmpty());
    }

    @Test
    void values_ShouldReturnAllValues_WhenEntriesExist() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Collection<String> values = redisMap.values();

        assertEquals(2, values.size());
        assertTrue(values.contains("value1"));
        assertTrue(values.contains("value2"));
    }

    @Test
    void values_ShouldReturnEmptyCollection_WhenEntriesNotExist() {
        Collection<String> values = redisMap.values();

        assertTrue(values.isEmpty());
    }

    @Test
    void entrySet_ShouldReturnAllEntries_WhenEntriesExist() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();

        assertEquals(2, entries.size());
    }

    @Test
    void entrySet_ShouldReturnEmptySet_WhenEntriesNotExist() {
        Set<Map.Entry<String, String>> entries = redisMap.entrySet();

        assertTrue(entries.isEmpty());
    }

    @Test
    void entrySet_ShouldContainCorrectKeyValuePairs() {
        redisMap.put("key1", "value1");
        Map.Entry<String, String> expectedEntry = Map.entry("key1", "value1");

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();

        assertTrue(entries.contains(expectedEntry));
    }
}
