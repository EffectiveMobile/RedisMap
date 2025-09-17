package unitTest;

import com.google.gson.Gson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redis.JedisConfig;
import org.redis.MapRedisImpl;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

class MapRedisTest {

    private final JedisConfig jedisConfig = new JedisConfig();
    private final JedisPool jedisPool = jedisConfig.getJedisPool();
    private Jedis resource;
    private final MapRedisImpl<String, String> mapRedis = new MapRedisImpl<>(String.class, String.class);
    private final Gson gson = new Gson();


    @BeforeEach
    void setUp() {
        resource = jedisPool.getResource();
    }

    @AfterEach
    void tearDown() {
        resource.flushDB();
        resource.close();
    }

    @Test
    void validSizeTest() {
        resource.set("Key", "Value");
        Assertions.assertEquals(1, mapRedis.size());
    }

    @Test
    void emptySizeTest() {
        Assertions.assertEquals(0, mapRedis.size());
    }

    @Test
    void validIsNotEmptyTest() {
        resource.set("Key", "Value");
        boolean empty = mapRedis.isEmpty();
        Assertions.assertFalse(empty);
    }

    @Test
    void validIsEmptyTest() {
        boolean empty = mapRedis.isEmpty();
        Assertions.assertTrue(empty);
    }

    @Test
    void validContainsKeyTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        boolean key = mapRedis.containsKey("Key");
        Assertions.assertTrue(key);
    }

    @Test
    void invalidContainsKeyTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        boolean key = mapRedis.containsKey("NotKey");
        Assertions.assertFalse(key);
    }

    @Test
    void validContainsValueTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        boolean value = mapRedis.containsValue("Value");
        Assertions.assertTrue(value);
    }

    @Test
    void invalidContainsValueTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        boolean value = mapRedis.containsValue("NotValue");
        Assertions.assertFalse(value);
    }

    @Test
    void validGetTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        String value = mapRedis.get("Key");
        Assertions.assertEquals("Value", value);
    }

    @Test
    void invalidGetTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        String value = mapRedis.get("Key1");
        Assertions.assertNull(value);
    }

    @Test
    void validPutTest() {
        String put = mapRedis.put("Key", "Value");
        System.out.println(put);
        Assertions.assertEquals("Value", put);
    }

    @Test
    void validRemoveTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        String value = mapRedis.remove("Key");
        Assertions.assertNotNull(value);
        Assertions.assertEquals("Value", value);
    }

    @Test
    void invalidRemoveTest() {
        String value = mapRedis.remove("Key");
        Assertions.assertNull(value);
    }

    @Test
    void validPutAllTest() {
        Map<String, String> map = new HashMap<>();
        map.put("Key", "Value");
        map.put("Key1", "Value1");
        mapRedis.putAll(map);
        String value = resource.get(gson.toJson("Key"));
        String value1 = resource.get(gson.toJson("Key1"));
        Assertions.assertEquals("\"Value\"", value);
        Assertions.assertEquals("\"Value1\"", value1);
        Assertions.assertEquals(2, resource.dbSize());
    }

    @Test
    void validClearTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        mapRedis.clear();
        String value = resource.get(gson.toJson("Key"));
        Assertions.assertNull(value);
        Assertions.assertEquals(0, resource.dbSize());
    }

    @Test
    void validKeySetTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        resource.set(gson.toJson("Key1"), gson.toJson("Value2"));
        Set<String> keys = mapRedis.keySet();
        Assertions.assertEquals(2, keys.size());
        Assertions.assertTrue(keys.contains("Key"));
        Assertions.assertTrue(keys.contains("Key1"));
        Assertions.assertFalse(keys.contains("Key2"));
    }

    @Test
    void validValuesTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        resource.set(gson.toJson("Key1"), gson.toJson("Value2"));
        Collection<String> values = mapRedis.values();
        Assertions.assertEquals(2, values.size());
        Assertions.assertTrue(values.contains("Value"));
        Assertions.assertTrue(values.contains("Value2"));
        Assertions.assertFalse(values.contains("Value3"));
    }

    @Test
    void validEntrySetTest() {
        resource.set(gson.toJson("Key"), gson.toJson("Value"));
        resource.set(gson.toJson("Key1"), gson.toJson("Value2"));
        Set<Map.Entry<String, String>> entries = mapRedis.entrySet();
        Assertions.assertEquals(2, entries.size());
        Assertions.assertTrue(entries.contains(Map.entry("Key", "Value")));
        Assertions.assertTrue(entries.contains(Map.entry("Key1", "Value2")));
        Assertions.assertFalse(entries.contains(Map.entry("Key", "Value3")));
    }


}
