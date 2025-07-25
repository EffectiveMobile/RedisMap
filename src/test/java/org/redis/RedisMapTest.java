package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class RedisMapTest {

    private RedisMap redisMap;

    @BeforeEach
    public void setUp() {
        this.redisMap = new RedisMap("field");
        this.redisMap.clear();
    }

    @Test
    void sizeTest() {
        redisMap.put("Key", "Value");
        assertEquals(1, redisMap.size());
    }


    @Test
    void EmptyTest() {
        redisMap.put("Key", "Value");
        redisMap.remove("Key");
        assertTrue(redisMap.isEmpty());

    }

    @Test
    void containsKeyTest() {
        redisMap.put("Key", "Value");
        assertTrue(redisMap.containsKey("Key"));
    }

    @Test
    void containsValueTest() {
        redisMap.put("Key", "Value");
        assertTrue(redisMap.containsValue("Value"));
    }


    @Test
    void getTest() {
        redisMap.put("Key", "Value");
        assertEquals("Value", redisMap.get("Key"));
    }


    @Test
    void putTest() {
        assertEquals("1", redisMap.put("Key", "Value"));
    }

    @Test
    void removeTest() {
        redisMap.put("Key", "Value");
        assertEquals("", redisMap.remove("Key"));
    }

    @Test
    void putAll() {
        Map<String, String> animals = new HashMap<>();
        animals.put("1", "cat");
        animals.put("2", "dog");
        animals.put("3", "cow");
        redisMap.putAll(animals);
        assertEquals(3, redisMap.size());
    }


    @Test
    void keySet() {
        redisMap.put("Key", "Value");
        assertIterableEquals(Set.of("Key"), redisMap.keySet());
    }

    @Test
    void values() {
        Map<String, String> animals = new HashMap<>();
        animals.put("1", "cat");
        animals.put("2", "dog");
        animals.put("3", "cow");
        redisMap.putAll(animals);
        assertIterableEquals(animals.values(), redisMap.values());
    }

    @Test
    void entrySet() {
        Map<String, String> animals = new HashMap<>();
        animals.put("1", "cat");
        animals.put("2", "dog");
        animals.put("3", "cow");
        redisMap.putAll(animals);
        assertIterableEquals(animals.entrySet(), redisMap.entrySet());
    }

}