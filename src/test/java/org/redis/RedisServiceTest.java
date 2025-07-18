package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redis.exception.RedisNotFoundKeyException;
import org.redis.service.RedisService;
import redis.clients.jedis.Jedis;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisServiceTest {

    @Mock
    private Jedis jedis;

    private RedisService redisService;

    @BeforeEach
    void setUp() {
        redisService = new RedisService(jedis);
    }

    @Test
    void createHash_ShouldCallHset() {
        String key = "test:hash";
        String field = "field1";
        String value = "value1";
        redisService.createHash(key, field, value);
        verify(jedis).hset(key, field, value);
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void deleteHashField_ShouldCallHdel() {
        String key = "test:hash";
        String field = "field1";
        redisService.deleteHashField(key, field);
        verify(jedis).hdel(key, field);
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void deleteKey_WhenKeyExists_ShouldCallDel() {
        String key = "test:key";
        when(jedis.exists(key)).thenReturn(true);
        redisService.deleteKey(key);
        verify(jedis).exists(key);
        verify(jedis).del(key);
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void deleteKey_WhenKeyNotExists_ShouldThrowException() {
        String key = "test:key";
        when(jedis.exists(key)).thenReturn(false);
        assertThrows(RedisNotFoundKeyException.class, () -> {
            redisService.deleteKey(key);
        });
        verify(jedis).exists(key);
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void exists_ShouldCallJedisExists() {
        String key = "test:key";
        when(jedis.exists(key)).thenReturn(true);
        boolean result = redisService.exists(key);
        assertTrue(result);
        verify(jedis).exists(key);
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void hashFieldExists_ShouldCallHexists() {
        String key = "test:hash";
        String field = "field1";
        when(jedis.hexists(key, field)).thenReturn(true);
        boolean result = redisService.hashFieldExists(key, field);
        assertTrue(result);
        verify(jedis).hexists(key, field);
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void getHashFindByKey_ShouldCallHgetAll() {
        String key = "test:hash";
        Map<String, String> expected = new HashMap<>();
        expected.put("field1", "value1");
        expected.put("field2", "value2");
        when(jedis.hgetAll(key)).thenReturn(expected);
        Map<String, String> result = redisService.getHashFindByKey(key);
        assertEquals(expected, result);
        verify(jedis).hgetAll(key);
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void closeConnections_WhenJedisNotNull_ShouldCallClose() {
        redisService.closeConnections();
        verify(jedis).close();
        verifyNoMoreInteractions(jedis);
    }

    @Test
    void closeConnections_WhenJedisNull_ShouldNotFail() {
        RedisService nullJedisService = new RedisService(null);
        assertDoesNotThrow(nullJedisService::closeConnections);
    }
}
