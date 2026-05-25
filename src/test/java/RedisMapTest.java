import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redis.RedisMap;
import redis.clients.jedis.Jedis;

import java.util.Collection;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisMapTest {

    private RedisMap map;

    @BeforeEach
    void setUp() {

        Jedis jedis = new Jedis("localhost", 6379);

        jedis.flushDB();

        map = new RedisMap(jedis);
    }

    @Test
    void putShouldStoreValue() {

        map.put("name", "Alex");

        assertEquals("Alex", map.get("name"));
    }

    @Test
    void removeShouldDeleteValue() {

        map.put("name", "Alex");

        String removed = map.remove("name");

        assertEquals("Alex", removed);

        assertEquals(null, map.get("name"));
    }

    @Test
    void containsKeyShouldReturnTrueWhenKeyExists() {

        map.put("name", "Alex");

        assertEquals(true, map.containsKey("name"));
    }

    @Test
    void containsKeyShouldReturnFalseWhenKeyDoesNotExist() {

        assertEquals(false, map.containsKey("unknown"));
    }

    @Test
    void sizeShouldReturnNumberOfElements() {

        map.put("a", "1");
        map.put("b", "2");

        assertEquals(2, map.size());
    }

    @Test
    void isEmptyShouldReturnTrueForEmptyMap() {

        assertEquals(true, map.isEmpty());
    }

    @Test
    void isEmptyShouldReturnFalseForNonEmptyMap() {

        map.put("a", "1");

        assertEquals(false, map.isEmpty());
    }

    @Test
    void clearShouldRemoveAllElements() {

        map.put("a", "1");
        map.put("b", "2");

        map.clear();

        assertEquals(0, map.size());
    }

    @Test
    void keySetShouldReturnAllKeys() {

        map.put("name", "Alex");
        map.put("age", "25");

        Set<String> keys = map.keySet();

        assertEquals(2, keys.size());

        assertEquals(true, keys.contains("name"));
        assertEquals(true, keys.contains("age"));
    }

    @Test
    void valuesShouldReturnAllValues() {

        map.put("name", "Alex");
        map.put("age", "25");

        Collection<String> values = map.values();

        assertEquals(2, values.size());

        assertEquals(true, values.contains("Alex"));
        assertEquals(true, values.contains("25"));
    }

    @Test
    void entrySetShouldReturnAllEntries() {

        map.put("name", "Alex");

        Set<Map.Entry<String, String>> entries = map.entrySet();

        assertEquals(1, entries.size());

        Map.Entry<String, String> entry = entries.iterator().next();

        assertEquals("name", entry.getKey());
        assertEquals("Alex", entry.getValue());
    }

    @Test
    void putShouldReturnOldValue() {

        map.put("name", "Alex");

        String old = map.put("name", "Bob");

        assertEquals("Alex", old);

        assertEquals("Bob", map.get("name"));
    }
}
