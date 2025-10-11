package org.redis;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import redis.clients.jedis.Jedis;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RedisMapTests {

    private final Jedis jedisMock = Mockito.mock(Jedis.class);

    @Test
    public void size_emptyMap_shouldReturnZero() {
        Assertions.assertEquals(0, new RedisMap(jedisMock).size());
    }

    @Test
    public void size_mapWithElements_shouldReturnActualSize() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");
        redisMap.put("a", "b");

        Assertions.assertEquals(1, redisMap.size());
    }

    @Test
    public void isEmpty_emptyMap_shouldReturnTrue() {
        Assertions.assertTrue(new RedisMap(jedisMock).isEmpty());
    }

    @Test
    public void containsKey_emptyMap_shouldReturnFalse() {
        Assertions.assertFalse(new RedisMap(jedisMock).containsKey("key"));
    }

    @Test
    public void containsKey_mapWithElements_shouldReturnTrue() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "b");

        Assertions.assertTrue(redisMap.containsKey("a"));
    }

    @Test
    public void containsKey_mapWithElementsButWithoutNeededKey_shouldReturnFalse() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("b", "b");

        Assertions.assertFalse(redisMap.containsKey("a"));
    }

    @Test
    public void containsKey_invalidTypeOfArgument_shouldThrowClassCastException() {
        Assertions.assertThrows(ClassCastException.class, () -> new RedisMap(jedisMock).containsKey(new Object()));
    }

    @Test
    public void containsValue_emptyMap_shouldReturnFalse() {
        Assertions.assertFalse(new RedisMap(jedisMock).containsValue("key"));
    }

    @Test
    public void containsValue_mapWithElements_shouldReturnTrue() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "a");

        Assertions.assertTrue(redisMap.containsValue("a"));
    }

    @Test
    public void containsValue_mapWithElementsButWithoutNeededKey_shouldReturnFalse() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("b", "b");

        Assertions.assertFalse(redisMap.containsValue("a"));
    }

    @Test
    public void containsValue_invalidTypeOfArgument_shouldThrowClassCastException() {
        Assertions.assertThrows(ClassCastException.class, () -> new RedisMap(jedisMock).containsKey(new Object()));
    }

    @Test
    public void get_emptyMap_shouldReturnNull() {
        Mockito.when(jedisMock.get(Mockito.anyString())).thenReturn(null);
        Assertions.assertNull(new RedisMap(jedisMock).get("a"));
    }

    @Test
    public void get_invalidTypeOfArgument_shouldThrowClassCastException() {
        Assertions.assertThrows(ClassCastException.class, () -> new RedisMap(jedisMock).get(new Object()));
    }

    @Test
    public void get_mapWithElements_shouldReturnElement() {
        Mockito.when(jedisMock.get(Mockito.anyString())).thenReturn("b");
        Assertions.assertEquals("b", new RedisMap(jedisMock).get("a"));
    }

    @Test
    public void put_withoutPreviousValue_shouldPutValueAndReturnNull() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        String previous = redisMap.put("a", "a");

        Assertions.assertNull(previous);
    }

    @Test
    public void put_withPreviousValue_shouldPutNewValueAndReturnPrevious() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(true);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");
        Mockito.when(jedisMock.get(Mockito.anyString())).thenReturn("a");

        String previous = redisMap.put("a", "a");

        Assertions.assertEquals("a", previous);
    }

    @Test
    public void put_withErrorWhileSettingValue_shouldThrowSavingKeyValueErrorException() {
        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("NOT OK");

        Assertions.assertThrows(SavingKeyValueErrorException.class, () -> new RedisMap(jedisMock).put("a", "a"));
    }

    @Test
    public void put_withPreviousValue_shouldReturnCorrectEntrySet() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "a");
        Assertions.assertEquals(1, redisMap.size());
        Assertions.assertEquals(Map.entry("a", "a"), redisMap.entrySet().stream().findFirst().orElse(null));
        Mockito.when(jedisMock.get(Mockito.anyString())).thenReturn("a");
        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(true);

        redisMap.put("a", "b");
        Assertions.assertEquals(Map.entry("a", "b"), redisMap.entrySet().stream().findFirst().orElse(null));
    }

    @Test
    public void remove_existingKey_shouldRemoveEntryAndReturnPrevious() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "a");

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(true);
        Mockito.when(jedisMock.getDel(Mockito.anyString())).thenReturn("a");

        Assertions.assertEquals("a", redisMap.remove("a"));
    }

    @Test
    public void remove_invalidArgumentType_shouldRemoveEntryAndReturnPrevious() {
        Assertions.assertThrows(ClassCastException.class, () -> new RedisMap(jedisMock).remove(new Object()));
    }

    @Test
    public void remove_nonExistingKey_shouldReturnNull() {
        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Assertions.assertNull(new RedisMap(jedisMock).remove("a"));
    }

    @Test
    public void putAll_withMap_shouldPutAllElements() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        Map<String, String> map = new HashMap<>();
        map.put("a", "a");
        map.put("b", "b");
        map.put("c", "c");

        redisMap.putAll(map);

        Assertions.assertEquals(3, redisMap.size());
    }

    @Test
    public void clear_withNonEmptyMap_shouldClearMap() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        Map<String, String> map = new HashMap<>();
        map.put("a", "a");
        map.put("b", "b");
        map.put("c", "c");

        redisMap.putAll(map);

        Mockito.when(jedisMock.keys(Mockito.anyString())).thenReturn(Set.of());
        redisMap.clear();
        Assertions.assertTrue(redisMap.isEmpty());
    }

    @Test
    public void keySet_removeElement_shouldRemoveElementFromMap() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "a");
        Set<String> keySet = redisMap.keySet();
        keySet.remove("a");

        Assertions.assertEquals(0, redisMap.size());
    }

    @Test
    public void values_removeElement_shouldRemoveElementFromMap() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "a");
        Collection<String> values = redisMap.values();
        values.remove("a");

        Assertions.assertEquals(0, redisMap.size());
    }

    @Test
    public void entrySet_removeElement_shouldRemoveElementFromMap() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "a");
        Set<Map.Entry<String, String>> entrySet = redisMap.entrySet();
        entrySet.remove(Map.entry("a", "a"));

        Assertions.assertEquals(0, redisMap.size());
    }

    @Test
    public void entrySet_removeAllElement_shouldRemoveElementsFromMap() {
        RedisMap redisMap = new RedisMap(jedisMock);

        Mockito.when(jedisMock.exists(Mockito.anyString())).thenReturn(false);
        Mockito.when(jedisMock.set(Mockito.anyString(), Mockito.anyString())).thenReturn("OK");

        redisMap.put("a", "a");
        redisMap.put("b", "c");
        Set<Map.Entry<String, String>> entrySet = redisMap.entrySet();
        entrySet.removeAll(List.of(Map.entry("a", "a"), Map.entry("b", "c")));

        Assertions.assertEquals(0, redisMap.size());
    }
}