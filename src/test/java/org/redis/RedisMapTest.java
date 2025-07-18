package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redis.service.RedisMap;
import org.redis.service.RedisService;
import redis.clients.jedis.Jedis;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RedisMapTest {

    @Mock
    private RedisService redisService;

    @Mock
    private Jedis jedis;

    private RedisMap redisMap;

    private final String TEST_MAP_KEY = "test:map";

    @BeforeEach
    void setUp() {
        redisMap = new RedisMap(redisService, TEST_MAP_KEY);
    }

    @Test
    void size_ShouldReturnMapSize() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("key1", "value1");
        mockMap.put("key2", "value2");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        int size = redisMap.size();
        assertEquals(2, size);
        verify(redisService).getHashFindByKey(TEST_MAP_KEY);
    }

    @Test
    void isEmpty_WhenMapEmpty_ShouldReturnTrue() {
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(Collections.emptyMap());
        assertTrue(redisMap.isEmpty());
    }

    @Test
    void isEmpty_WhenMapNotEmpty_ShouldReturnFalse() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("key1", "value1");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        assertFalse(redisMap.isEmpty());
    }

    @Test
    void containsKey_WhenKeyExists_ShouldReturnTrue() {
        when(redisService.hashFieldExists(TEST_MAP_KEY, "existingKey")).thenReturn(true);
        assertTrue(redisMap.containsKey("existingKey"));
    }

    @Test
    void containsKey_WhenKeyNotExists_ShouldReturnFalse() {
        when(redisService.hashFieldExists(TEST_MAP_KEY, "nonExistingKey")).thenReturn(false);
        assertFalse(redisMap.containsKey("nonExistingKey"));
    }

    @Test
    void containsValue_WhenValueExists_ShouldReturnTrue() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("key1", "searchValue");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        assertTrue(redisMap.containsValue("searchValue"));
    }

    @Test
    void containsValue_WhenValueNotExists_ShouldReturnFalse() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("key1", "otherValue");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        assertFalse(redisMap.containsValue("searchValue"));
    }

    @Test
    void get_WhenKeyExists_ShouldReturnValue() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("testKey", "testValue");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        String value = redisMap.get("testKey");
        assertEquals("testValue", value);
    }

    @Test
    void get_WhenKeyNotExists_ShouldReturnNull() {
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(Collections.emptyMap());
        String value = redisMap.get("nonExistingKey");
        assertNull(value);
    }

    @Test
    void put_ShouldCallCreateHash() {
        redisMap.put("newKey", "newValue");
        verify(redisService).createHash(TEST_MAP_KEY, "newKey", "newValue");
    }

    @Test
    void remove_WhenKeyExists_ShouldDeleteAndReturnValue() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("keyToRemove", "valueToReturn");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        String removedValue = redisMap.remove("keyToRemove");
        assertEquals("valueToReturn", removedValue);
        verify(redisService).deleteHashField(TEST_MAP_KEY, "keyToRemove");
    }

    @Test
    void remove_WhenKeyNotExists_ShouldReturnNull() {
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(Collections.emptyMap());
        String removedValue = redisMap.remove("nonExistingKey");
        assertNull(removedValue);
        verify(redisService, never()).deleteHashField(anyString(), anyString());
    }

    @Test
    void putAll_ShouldPutAllEntries() {
        Map<String, String> entries = new HashMap<>();
        entries.put("key1", "value1");
        entries.put("key2", "value2");
        redisMap.putAll(entries);
        verify(redisService).createHash(TEST_MAP_KEY, "key1", "value1");
        verify(redisService).createHash(TEST_MAP_KEY, "key2", "value2");
    }

    @Test
    void clear_ShouldCallDeleteKey() {
        redisMap.clear();
        verify(redisService).deleteKey(TEST_MAP_KEY);
    }

    @Test
    void keySet_ShouldReturnAllKeys() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("key1", "value1");
        mockMap.put("key2", "value2");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        Set<String> keys = redisMap.keySet();
        assertEquals(2, keys.size());
        assertTrue(keys.contains("key1"));
        assertTrue(keys.contains("key2"));
    }

    @Test
    void values_ShouldReturnAllValues() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("key1", "value1");
        mockMap.put("key2", "value2");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        Collection<String> values = redisMap.values();
        assertEquals(2, values.size());
        assertTrue(values.contains("value1"));
        assertTrue(values.contains("value2"));
    }

    @Test
    void entrySet_ShouldReturnAllEntries() {
        Map<String, String> mockMap = new HashMap<>();
        mockMap.put("key1", "value1");
        mockMap.put("key2", "value2");
        when(redisService.getHashFindByKey(TEST_MAP_KEY)).thenReturn(mockMap);
        Set<Map.Entry<String, String>> entries = redisMap.entrySet();
        assertEquals(2, entries.size());
        assertTrue(entries.stream().anyMatch(e -> e.getKey().equals("key1") && e.getValue().equals("value1")));
        assertTrue(entries.stream().anyMatch(e -> e.getKey().equals("key2") && e.getValue().equals("value2")));
    }
}
