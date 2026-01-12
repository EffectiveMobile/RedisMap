package org.redis;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;


import static org.junit.jupiter.api.Assertions.*;


class MyRedisTest {


	private MyRedis myRedis;

	@BeforeEach
	void setUp() {

		myRedis = new MyRedis("localhost", 6379);
		myRedis.clear();

		myRedis.put("key1", "value1");
		myRedis.put("Ключ2", "Значение2");
		myRedis.put("key3", "value3");
		myRedis.put("Ключ4", "Значение4");
	}

	@Test
	void size() {
		assertEquals(4, myRedis.size());
		myRedis.put("key5", "value5");
		assertEquals(5, myRedis.size());
	}

	@Test
	void isEmpty() {
		assertFalse(myRedis.isEmpty());
	}

	@Test
	void containsKey() {
		assertTrue(myRedis.containsKey("key1"));
		assertFalse(myRedis.containsKey("key2"));
	}

	@Test
	void containsValue() {
		assertTrue(myRedis.containsValue("value1"));
		assertFalse(myRedis.containsValue("value2"));
	}

	@Test
	void get() {
		assertEquals("value1", myRedis.get("key1"));
		assertEquals("Значение2", myRedis.get("Ключ2"));
	}

	@Test
	void put() {
		assertFalse(myRedis.containsKey("key5"));
		myRedis.put("key5", "value5");
		assertTrue(myRedis.containsKey("key5"));
	}

	@Test
	void remove() {
		assertTrue(myRedis.containsKey("key1"));
		myRedis.remove("key1");
		assertFalse(myRedis.containsKey("key1"));
	}

	@Test
	void putAll() {
		assertFalse(myRedis.containsKey("Ключ6"));
		assertFalse(myRedis.containsKey("Ключ7"));
		myRedis.putAll(Map.of("Ключ6", "Значение6", "Ключ7", "Значение7"));
		assertTrue(myRedis.containsKey("Ключ6"));
		assertTrue(myRedis.containsKey("Ключ7"));
	}

	@Test
	void clear() {
		assertFalse(myRedis.isEmpty());
		myRedis.clear();
		assertTrue(myRedis.isEmpty());
	}

	@Test
	void keySet() {
		assertTrue(myRedis.keySet().contains("key1"));
		assertEquals(4, myRedis.keySet().size());
	}

	@Test
	void values() {
		assertEquals(4, myRedis.values().size());
		assertEquals("Значение2", myRedis.values().toArray()[1]);
	}

	@Test
	void entrySet() {
		assertEquals(4, myRedis.entrySet().size());
		assertTrue(myRedis.entrySet().contains(Map.entry("key1", "value1")));
	}
}