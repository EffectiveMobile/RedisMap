package org.redis;

import org.junit.jupiter.api.*;
import redis.clients.jedis.JedisPool;

import java.util.Map;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RedisMapTest {

    private RedisMap redisMap;

    @BeforeAll
    void setup() {
        var jedisPool = new JedisPool("localhost", 6379);
        redisMap = new RedisMap(jedisPool, "testnamespace");
        redisMap.clear();
    }

    @AfterEach
    void tearDown() {
        redisMap.clear();
    }

    @Test
    void sizeTest() {
        var result = redisMap.size();
        Assertions.assertEquals(0, result);
    }

    @Test
    void isEmptyTest() {
        var resultMapIsEmpty = redisMap.isEmpty();
        redisMap.put("key", "value");
        var resultMapNotEmpty = redisMap.isEmpty();
        Assertions.assertTrue(resultMapIsEmpty);
        Assertions.assertFalse(resultMapNotEmpty);
    }

    @Test
    void getTest() {
        var key = "key";
        var expectedValue = "value";
        redisMap.put(key, expectedValue);
        var resultValue = redisMap.get(key);
        Assertions.assertEquals(expectedValue, resultValue);
    }

    @Test
    void putTest() {
        var key = "key";
        var expectedValue = "value";
        redisMap.put(key, expectedValue);
        var size = redisMap.size();
        var resultValue = redisMap.get(key);
        Assertions.assertEquals(1, size);
        Assertions.assertEquals(expectedValue, resultValue);
    }

    @Test
    void removeTest() {
        var expectedValue = "value";
        redisMap.put("key", expectedValue);
        var removedValue = redisMap.remove("key");
        var isEmpty = redisMap.isEmpty();
        Assertions.assertEquals(expectedValue, removedValue);
        Assertions.assertTrue(isEmpty);
    }

    @Test
    void keySetTest() {
        String key1 = "key1", key2 = "key2";
        String value1 = "value1", value2 = "value2";
        redisMap.put(key1, value1);
        redisMap.put(key2, value2);
        var result = redisMap.keySet();
        Assertions.assertEquals(2, result.size());
        Assertions.assertTrue(result.contains(key1));
        Assertions.assertTrue(result.contains(key2));
    }

    @Test
    void containsKeyTest() {
        var key1 = "key1";
        var value1 = "value1";
        redisMap.put(key1, value1);
        var containsKey = redisMap.containsKey(key1);
        Assertions.assertTrue(containsKey);
    }

    @Test
    void containsValueTest() {
        var key1 = "key1";
        var value1 = "value1";
        var value2 = "value2";
        redisMap.put(key1, value1);
        var containsValue = redisMap.containsValue(value1);
        var notContainsValue = redisMap.containsValue(value2);
        Assertions.assertTrue(containsValue);
        Assertions.assertFalse(notContainsValue);
    }

    @Test
    void putAllTest() {
        String key1 = "key1", key2 = "key2";
        String value1 = "value1", value2 = "value2";
        Map<String, String> map = Map.of(
                key1, value1,
                key2, value2
        );

        redisMap.putAll(map);
        var containsKey1 = redisMap.containsKey(key1);
        var containsKey2 = redisMap.containsKey(key2);
        var containsValue1 = redisMap.containsValue(value1);
        var containsValue2 = redisMap.containsValue(value2);
        Assertions.assertTrue(containsKey1);
        Assertions.assertTrue(containsKey2);
        Assertions.assertTrue(containsValue1);
        Assertions.assertTrue(containsValue2);

    }

    @Test
    void valuesTest() {
        Map<String, String> map = Map.of(
                "key1", "value1",
                "key2", "value1"
        );
        var expectedValues = map.values();
        redisMap.putAll(map);

        var resultValues = redisMap.values();

        Assertions.assertEquals(expectedValues.size(), resultValues.size());
        Assertions.assertTrue(resultValues.containsAll(expectedValues));
    }

    @Test
    void entrySetTest() {
        Map<String, String> map = Map.of(
                "key1", "value1",
                "key2", "value1"
        );
        redisMap.putAll(map);

        var expectedEntrySet = map.entrySet();
        var resultEntrySet = redisMap.entrySet();

        Assertions.assertEquals(expectedEntrySet.size(), resultEntrySet.size());
        Assertions.assertTrue(resultEntrySet.containsAll(expectedEntrySet));
    }
}
