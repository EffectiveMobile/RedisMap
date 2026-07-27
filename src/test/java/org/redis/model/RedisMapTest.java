package org.redis.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import redis.clients.jedis.Jedis;

class RedisMapTest {

  private static Jedis jedis;
  private Map<String, TestUser> map;
  private TestUser user1 = new TestUser("Name", "LastName", 21);
  private TestUser user2 = new TestUser("John", "Doe", 66);
  private TestUser user3 = new TestUser("Matvey", "Testoviy", 18);

  @BeforeAll
  public static void setup() {
    jedis = new Jedis("localhost", 6379);
    jedis.connect();
  }

  @AfterAll
  public static void shutDown() {
    if (jedis != null) {
      jedis.close();
    }
  }

  @BeforeEach
  void setupJedis() {
    jedis.del("test:users");
    map = new RedisMap<>(jedis, "test:users", String.class, TestUser.class);
  }

  @Test
  void size_shouldReturnCorrectSize_When_AddingValues() {
    assertEquals(0, map.size());

    map.put("1", user1);
    map.put("2", user2);
    map.put("3", user3);
  }

  @Test
  void size_shouldReturnCorrectSize_When_RemovingValues() {
    map.put("1", user1);
    map.put("2", user2);
    map.put("3", user3);

    assertEquals(3, map.size());

    map.remove("3");

    assertEquals(2, map.size());

    map.clear();

    assertEquals(0, map.size());
  }

  @Test
  void isEmpty_ShouldReturnFalse_When_NotEmpty() {

    map.put("1", user1);
    assertFalse(map.isEmpty());

    map.put("2", user2);
    assertFalse(map.isEmpty());

    map.remove("1");
    assertFalse(map.isEmpty());
  }

 @Test
  void isEmpty_ShouldReturnTrue_When_Empty() {
    assertTrue(map.isEmpty());

    map.put("1", user1);
    map.put("2", user2);
    map.remove("1");

    map.clear();
    assertTrue(map.isEmpty());

  }

  @Test
  void containsKey() {
    assertFalse(map.containsKey("1"));

    map.put("1", user1);
    assertTrue(map.containsKey("1"));
    assertFalse(map.containsKey("2"));

    map.put("2", user2);
    map.remove("1");
    assertFalse(map.containsKey("1"));
    assertTrue(map.containsKey("2"));

    map.clear();
    assertFalse(map.containsKey("1"));
    assertFalse(map.containsKey("2"));

  }

  @Test
  void containsValue_ShouldReturnTrue_After_ValuesAdded() {

    map.put("1", user1);
    assertTrue(map.containsValue(user1));

    map.put("2", user2);
    assertTrue(map.containsValue(user2));
    assertTrue(map.containsValue(user1));
  }

  @Test
  void containsValue_ShouldReturnFalse_After_ValuesRemoved() {

    map.put("1", user1);

    map.put("2", user2);

    map.remove("1");
    assertFalse(map.containsValue(user1));
    assertTrue(map.containsValue(user2));

    map.clear();
    assertFalse(map.containsValue(user1));
    assertFalse(map.containsValue(user2));
  }

  @Test
  void get_ShouldReturnNull_When_ValuesNotExist() {
    assertNull(map.get("1"));

    map.put("1", user1);
    map.put("2", user2);

    map.remove("1");
    assertNull(map.get("1"));

    map.clear();
    assertNull(map.get("1"));
    assertNull(map.get("2"));

  }
  @Test
  void get_ShouldReturnValue_When_ValueExist() {

    map.put("1", user1);
    assertEquals(user1, map.get("1"));

    map.put("2", user2);
    assertEquals(user1, map.get("1"));
    assertEquals(user2, map.get("2"));
  }

  @Test
  void put_ShouldContainNewValueAndReturnNull_When_AddingNonExistentKey() {
    assertNull(map.put("1", user1));

    assertNull(map.put("2", user3));

  }

  @Test
  void put_ShouldContainNewValueAndReturnOldValue_When_OverridingKey() {

    map.put("1", user1);
    assertEquals(user1, map.put("1", user2));

    assertTrue(map.containsValue(user2));
    assertFalse(map.containsValue(user1));
    assertTrue(map.containsKey("1"));

    map.put("2", user3);
    assertEquals(user3, map.get("2"));
    assertEquals(user3, map.put("2", user1));
  }

  @Test
  void remove() {
    assertNull(map.remove("1"));

    assertEquals(0, map.size());

    map.put("2", user2);
    assertEquals(1, map.size());
    assertNull(map.remove("1"));
    assertEquals(user2, map.remove("2"));
    assertEquals(0, map.size());

  }

  @Test
  void putAll() {
    assertTrue(map.isEmpty());

    map.putAll(Map.of("1", user1, "2", user2, "3", user3));
    assertFalse(map.isEmpty());
    assertEquals(3, map.size());

    map.putAll(Map.of("4", user1, "3", user2, "5", user3));
    assertEquals(5, map.size());

  }

  @Test
  void clear() {
    assertTrue(map.isEmpty());
    map.put("1", user1);
    map.put("2", user2);
    map.putAll(Map.of("3", user1, "4", user2, "5", user3));
    assertFalse(map.isEmpty());

    map.clear();
    assertTrue(map.isEmpty());
  }

  @Test
  void keySet() {
    assertEquals(Collections.emptySet(), map.keySet());

    map.putAll(Map.of("1", user1, "2", user2, "3", user3));
    assertEquals(3, map.keySet().size());
    assertEquals(Set.of("1", "2", "3"), map.keySet());

    map.put("4", user2);
    map.put("5", user1);
    assertEquals(5, map.keySet().size());
    assertEquals(Set.of("1", "2", "3", "4", "5"), map.keySet());

    map.clear();
    assertEquals(Collections.emptySet(), map.keySet());
  }

  @Test
  void values() {
    assertEquals(Collections.emptyList(), map.values());
    map.putAll(Map.of("1", user1, "2", user2, "3", user3));

    assertTrue( map.values().containsAll(List.of(user1, user2, user3)));

    map.put("4", user2);
    map.put("5", user1);
    assertTrue( map.values().containsAll(List.of(user1, user2, user3, user2, user1)));

    map.clear();
    assertEquals(Collections.emptyList(), map.values());

  }

  @Test
  void entrySet() {
    assertEquals(Collections.emptySet(), map.entrySet());

    Map<String, TestUser> testMap = new java.util.HashMap<>(
        Map.of("1", user1, "2", user2, "3", user3));
    map.putAll(testMap);
    assertEquals(testMap.entrySet(), map.entrySet());

    map.put("4", user3);
    map.put("5", user1);
    testMap.put("4", user3);
    testMap.put("5", user1);

    assertEquals(testMap.entrySet(), map.entrySet());

    map.clear();
    assertEquals(Collections.emptySet(), map.entrySet());
  }
}