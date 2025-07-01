import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.redis.RedisMap;
import redis.clients.jedis.Jedis;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class RedisMapTest {
  private Jedis jedis;
  private RedisMap redisMap;

  @BeforeEach
  void setUp() {
    jedis = new Jedis("localhost", 6379);
    redisMap = new RedisMap(jedis);
    jedis.flushDB();
  }

  @AfterEach
  void tearDown() {
    jedis.close();
  }

  @Test
  void testPutAndGet() {
    redisMap.put("key1", "value1");
    assertEquals("value1", redisMap.get("key1"));
  }

  @Test
  void testSizeAndIsEmpty() {
    assertTrue(redisMap.isEmpty());
    redisMap.put("key1", "value1");
    assertFalse(redisMap.isEmpty());
    assertEquals(1, redisMap.size());
  }

  @Test
  void testContainsKey() {
    redisMap.put("key1", "value1");
    assertTrue(redisMap.containsKey("key1"));
    assertFalse(redisMap.containsKey("key2"));
  }

  @Test
  void testRemove() {
    redisMap.put("key1", "value1");
    assertEquals("value1", redisMap.remove("key1"));
    assertNull(redisMap.get("key1"));
  }

  @Test
  void testClear() {
    redisMap.put("key1", "value1");
    assertEquals(1, jedis.keys("*").size());
    redisMap.clear();
    assertEquals(0,jedis.keys("*").size());
  }

  @Test
  void testPutAll(){
    redisMap.putAll(Map.of("key1", "value1","key2","value2"));
    assertEquals("value1", redisMap.get("key1"));
    assertEquals("value2", redisMap.get("key2"));
  }
}
