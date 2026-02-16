package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

import java.util.*;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

class RedisMapTest {

    private Jedis jedisMock;
    private RedisMap redisMap;

    @BeforeEach
    void setUp() {
        this.jedisMock = mock(Jedis.class);
        this.redisMap = new RedisMap(jedisMock);
    }

    @Test
    void size() {
        when(jedisMock.dbSize()).thenReturn(3L);
        int size = redisMap.size();
        verify(jedisMock).dbSize();
        assertEquals(3, size);
    }

    @Test
    void isEmpty1() {
        when(jedisMock.dbSize()).thenReturn(3L);
        boolean isEmpty = redisMap.isEmpty();
        verify(jedisMock).dbSize();
        assertFalse(isEmpty);
    }

    @Test
    void isEmpty2() {
        when(jedisMock.dbSize()).thenReturn(0L);
        boolean isEmpty = redisMap.isEmpty();
        verify(jedisMock).dbSize();
        assertTrue(isEmpty);
    }

    @Test
    void containsKey() {
        when(jedisMock.get("key 1")).thenReturn("value 1");
        boolean result = redisMap.containsKey("key 1");
        verify(jedisMock).get("key 1");
        assertTrue(result);
    }

    @Test
    void containsValue() {
        ScanResult<String> scanResult = mock(ScanResult.class);
        when(scanResult.getResult()).thenReturn(List.of("key 1", "key 2", "key 3"));
        when(scanResult.getCursor()).thenReturn("0");

        when(jedisMock.scan(anyString(), any(ScanParams.class)))
                .thenReturn(scanResult);

        when(jedisMock.mget(any(String[].class)))
                .thenReturn(List.of("value 1", "value 2", "value 3"));

        boolean containsValue = redisMap.containsValue("value 2");
        verify(jedisMock).scan(anyString(), any(ScanParams.class));

        ArgumentCaptor<String[]> argumentCaptor = ArgumentCaptor.forClass(String[].class);
        verify(jedisMock).mget(argumentCaptor.capture());
        String[] capturedKeys = argumentCaptor.getValue();
        assertEquals(3, capturedKeys.length);
        assertEquals(Set.of("key 1", "key 2", "key 3"), new HashSet<>(Arrays.asList(capturedKeys)));

        assertTrue(containsValue);
    }

    @Test
    void get() {
        when(jedisMock.get("Key 1")).thenReturn("Value 1");
        String result = redisMap.get("Key 1");
        verify(jedisMock).get("Key 1");
        assertEquals("Value 1", result);
    }

    @Test
    void put1() {
        when(jedisMock.get("Key 1")).thenReturn(null);
        String result = redisMap.put("Key 1", "Value 1");
        verify(jedisMock).get("Key 1");
        assertEquals(null, result);
    }

    @Test
    void put2() {
        when(jedisMock.get("Key 1")).thenReturn("Value 1");
        String result = redisMap.put("Key 1", "Value 2");
        verify(jedisMock).get("Key 1");
        assertEquals("Value 1", result);
    }

    @Test
    void remove() {
        when(jedisMock.get("Key 1")).thenReturn("Value 1");
        String result = redisMap.remove("Key 1");
        verify(jedisMock).del("Key 1");
        assertEquals("Value 1", result);
    }

    @Test
    void putAll() {
        Map<String, String> input = Map.of("Key 1", "Value 1", "Key 2", "Value 2", "Key 3", "Value 3");
        redisMap.putAll(input);

        ArgumentCaptor<String[]> captor = ArgumentCaptor.forClass(String[].class);
        verify(jedisMock).mset(captor.capture());
        String[] kvArray = captor.getValue();

        Map<String, String> actual = new HashMap<>();
        for (int i = 0; i < kvArray.length; i += 2) {
            actual.put(kvArray[i], kvArray[i + 1]);
        }
        assertEquals(input, actual);
    }

    @Test
    void clear() {
        redisMap.clear();
        verify(jedisMock).flushDB();
    }

    @Test
    void keySet() {
        ScanResult<String> scanResult = mock(ScanResult.class);
        when(scanResult.getResult()).thenReturn(List.of("key1", "key2", "key3"));
        when(scanResult.getCursor()).thenReturn("0");

        when(jedisMock.scan(anyString(), any(ScanParams.class)))
                .thenReturn(scanResult);

        Set<String> keySet = redisMap.keySet();

        verify(jedisMock).scan(anyString(), any(ScanParams.class));
        assertEquals(Set.of("key1", "key2", "key3"), keySet);
    }

    @Test
    void values() {
        ScanResult<String> scanResult = mock(ScanResult.class);
        when(scanResult.getResult()).thenReturn(List.of("key1", "key2", "key3"));
        when(scanResult.getCursor()).thenReturn("0");

        when(jedisMock.scan(anyString(), any(ScanParams.class)))
                .thenReturn(scanResult);

        when(jedisMock.mget("key1", "key2", "key3"))
                .thenReturn(List.of("value1", "value2", "value3"));

        Collection<String> values = redisMap.values();
        assertTrue(values.containsAll(List.of("value1", "value2", "value3")));

        verify(jedisMock).scan(anyString(), any(ScanParams.class));

        ArgumentCaptor<String> argumentCaptor = ArgumentCaptor.forClass(String.class);
        verify(jedisMock).mget(argumentCaptor.capture(), argumentCaptor.capture(), argumentCaptor.capture());
        List<String> capturedKeys = argumentCaptor.getAllValues();
        assertTrue(capturedKeys.containsAll(List.of("key1", "key2", "key3")));
    }

    @Test
    void entrySet() {
        ScanResult<String> scanResult = mock(ScanResult.class);
        when(scanResult.getResult()).thenReturn(List.of("key1", "key2", "key3"));
        when(scanResult.getCursor()).thenReturn("0");

        when(jedisMock.scan(anyString(), any(ScanParams.class)))
                .thenReturn(scanResult);

        when(jedisMock.mget("key1", "key2", "key3"))
                .thenReturn(List.of("value1", "value2", "value3"));

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();

        assertEquals(3, entries.size());
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("key1", "value1")));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("key2", "value2")));
        assertTrue(entries.contains(new AbstractMap.SimpleEntry<>("key3", "value3")));

        verify(jedisMock).scan(anyString(), any(ScanParams.class));

        ArgumentCaptor<String> argumentCaptor = ArgumentCaptor.forClass(String.class);
        verify(jedisMock).mget(argumentCaptor.capture(), argumentCaptor.capture(), argumentCaptor.capture());
        List<String> capturedKeys = argumentCaptor.getAllValues();
        assertTrue(capturedKeys.containsAll(List.of("key1", "key2", "key3")));
    }
}