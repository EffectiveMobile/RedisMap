import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redis.RedisMap;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class RedisMapTest {

    private RedisMap redisMap;

    @BeforeEach
    public void init() {
        redisMap = new RedisMap("test");
    }

    @Test
    public void putAndGetTest() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertEquals("value1", redisMap.get("key1"));
        assertEquals("value2", redisMap.get("key2"));
    }

    @Test
    public void removeTest() {
        redisMap.put("key1", "value1");

        assertEquals("value1", redisMap.remove("key1"));
        assertNull(redisMap.get("key1"));
    }

    @Test
    public void sizeTest() {
        redisMap.clear();
        redisMap.put("key1", "value1");
        assertEquals(1, redisMap.size());
    }

    @Test
    public void isEmptyTest() {
        redisMap.clear();

        assertTrue(redisMap.isEmpty());
    }

    @Test
    public void containsKeyTest() {
        redisMap.put("key1", "value1");
        assertTrue(redisMap.containsKey("key1"));
    }

    @Test
    public void containsValueTest() {
        redisMap.put("key1", "value1");
        assertTrue(redisMap.containsValue("value1"));
    }

    @Test
    void testPutAllAndKeySet() {
        redisMap.clear();
        redisMap.putAll(Map.of("one", "1", "two", "2"));
        assertTrue(redisMap.keySet().contains("one"));
        assertTrue(redisMap.values().contains("2"));
    }
}
