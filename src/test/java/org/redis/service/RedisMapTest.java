package org.redis.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redis.exception.RedisOperationException;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.exceptions.JedisException;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisMapTest {

    private static final String TEST_MAP_NAME = "test:map";

    @Mock
    private Jedis jedis;

    private RedisMap redisMap;

    @BeforeEach
    void setUp() {
        redisMap = new RedisMap(TEST_MAP_NAME, jedis);
    }

    // size
    @Test
    void size_shouldReturnCorrectSize() {
        when(jedis.hlen(TEST_MAP_NAME)).thenReturn(2L);
        assertEquals(2, redisMap.size());
    }

    @Test
    void size_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hlen(TEST_MAP_NAME)).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.size());
    }

    // isEmpty
    @Test
    void isEmpty_shouldReturnTrueWhenEmpty() {
        when(jedis.hlen(TEST_MAP_NAME)).thenReturn(0L);
        assertTrue(redisMap.isEmpty());
    }

    // containsKey
    @Test
    void containsKey_shouldReturnTrueForExistingKey() {
        when(jedis.hexists(TEST_MAP_NAME, "existing")).thenReturn(true);
        assertTrue(redisMap.containsKey("existing"));
    }

    @Test
    void containsKey_shouldReturnFalseForNullKey() {
        assertFalse(redisMap.containsKey(null));
    }

    @Test
    void containsKey_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hexists(TEST_MAP_NAME, "existing")).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.containsKey("existing"));
    }

    // get
    @Test
    void get_shouldReturnValueForExistingKey() {
        when(jedis.hget(TEST_MAP_NAME, "key")).thenReturn("value");
        assertEquals("value", redisMap.get("key"));
    }

    @Test
    void get_shouldReturnNullForNonExistentKey() {
        when(jedis.hget(TEST_MAP_NAME, "nonexistent")).thenReturn(null);
        assertNull(redisMap.get("nonexistent"));
    }

    @Test
    void get_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hget(TEST_MAP_NAME, "key")).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.get("key"));
    }

    // put
    @Test
    void put_shouldReturnPreviousValue() {
        when(jedis.hget(TEST_MAP_NAME, "key")).thenReturn("oldValue");
        assertEquals("oldValue", redisMap.put("key", "newValue"));
        verify(jedis).hset(TEST_MAP_NAME, "key", "newValue");
    }

    @Test
    void put_shouldThrowForNullKey() {
        assertThrows(NullPointerException.class, () -> redisMap.put(null, "value"));
    }

    @Test
    void put_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hset(TEST_MAP_NAME, "key", "newValue")).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.put("key", "newValue"));
    }

    // remove
    @Test
    void remove_shouldReturnPreviousValue() {
        when(jedis.hget(TEST_MAP_NAME, "key")).thenReturn("value");
        when(jedis.hdel(TEST_MAP_NAME, "key")).thenReturn(1L);
        assertEquals("value", redisMap.remove("key"));
    }

    @Test
    void remove_shouldReturnNullForNonExistentKey() {
        when(jedis.hget(TEST_MAP_NAME, "nonexistent")).thenReturn(null);
        assertNull(redisMap.remove("nonexistent"));
        verify(jedis, never()).hdel(anyString(), anyString());
    }

    @Test
    void remove_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hget(TEST_MAP_NAME, "key")).thenReturn("value");
        when(jedis.hdel(TEST_MAP_NAME, "key")).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.remove("key"));
    }

    //putAll
    @Test
    void putAll_ValidMapCallsHSet() {
        Map<String, String> validMap = new HashMap<>();
        validMap.put("key1", "value1");
        validMap.put("key2", "value2");

        redisMap.putAll(validMap);

       verify(jedis).hset(anyString(), eq(validMap));
    }

    @Test
    void putAll_MapWithNullKey_ExcludesNullKey() {
        Map<String, String> mapWithNullKey = new HashMap<>();
        mapWithNullKey.put(null, "value1");
        mapWithNullKey.put("key2", "value2");

        redisMap.putAll(mapWithNullKey);

        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("key2", "value2");

        verify(jedis).hset(anyString(), eq(expectedMap));
    }

    @Test
    void putAll_NullMapThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> redisMap.putAll(null));
    }

    @Test
    void putAll_ThrowsRedisOperationException() {
        Map<String, String> validMap = new HashMap<>();
        validMap.put("key1", "value1");

        // Настраиваем mock Jedis для выбрасывания исключения
        Mockito.doThrow(new JedisException("Redis error")).when(jedis).hset(Mockito.anyString(), Mockito.any());

        assertThrows(RedisOperationException.class, () -> redisMap.putAll(validMap));
    }

    // clear
    @Test
    void clear_shouldDeleteMap() {
        redisMap.clear();
        verify(jedis).del(TEST_MAP_NAME);
    }

    @Test
    void clear_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.del(TEST_MAP_NAME)).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.clear());
    }

    // keySet
    @Test
    void keySet_shouldReturnKeys() {
        Set<String> keys = Set.of("key1", "key2");
        when(jedis.hkeys(TEST_MAP_NAME)).thenReturn(keys);
        assertEquals(keys, redisMap.keySet());
    }

    @Test
    void keySet_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hkeys(TEST_MAP_NAME)).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.keySet());
    }

    // values
    @Test
    void values_shouldReturnValues() {
        List<String> values = List.of("value1", "value2");
        when(jedis.hvals(TEST_MAP_NAME)).thenReturn(values);
        assertEquals(values, redisMap.values());
    }

    @Test
    void values_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hvals(TEST_MAP_NAME)).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.values());
    }

    // entrySet
    @Test
    void entrySet_shouldReturnEntries() {
        Map<String, String> map = Map.of("key1", "value1", "key2", "value2");
        when(jedis.hgetAll(TEST_MAP_NAME)).thenReturn(map);
        assertEquals(map.entrySet(), redisMap.entrySet());
    }

    @Test
    void entrySet_shouldThrowRedisOperationExceptionOnError() {
        when(jedis.hgetAll(TEST_MAP_NAME)).thenThrow(new JedisException("Connection error"));
        assertThrows(RedisOperationException.class, () -> redisMap.entrySet());
    }

    // close
    @Test
    void close_shouldCloseJedis() {
        redisMap.close();
        verify(jedis).close();
    }

    @Test
    void close_shouldThrowRedisOperationExceptionOnError() {
        doThrow(new JedisException("Connection error")).when(jedis).close();
        assertThrows(RedisOperationException.class, () -> redisMap.close());
        verify(jedis).close();
    }

}