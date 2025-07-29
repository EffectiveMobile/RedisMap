package org.redis.service;

import org.junit.jupiter.api.*;


import org.testcontainers.containers.GenericContainer;
import org.testcontainers.utility.DockerImageName;
import redis.clients.jedis.JedisPooled;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;


class RedisMapIntegrationTest {

    private RedisMap redisMap;
    private static JedisPooled jedis;

    static GenericContainer<?> redis =
            new GenericContainer<>(DockerImageName.parse("redis:7.2-alpine"))
                    .withExposedPorts(6379);

    @BeforeAll
    static void beforeAll() {
        redis.start();

        jedis = new JedisPooled(
                redis.getHost(),
                redis.getFirstMappedPort()
        );
    }

    @AfterAll
    static void afterAll() {
        if (jedis != null) {
            jedis.close();
        }
        redis.stop();
    }

    @BeforeEach
    void setUp() {
        redisMap = new RedisMap(jedis,"test:map");
        jedis.del("test:map");
    }


    @Test
    void testBasicOperations() {
        assertAll(
                () -> assertTrue(redisMap.isEmpty()),
                () -> assertEquals(0, redisMap.size()),
                () -> assertNull(redisMap.put("key1", "value1")),
                () -> assertEquals("value1", redisMap.get("key1")),
                () -> assertEquals(1, redisMap.size()),
                () -> assertFalse(redisMap.isEmpty()),
                () -> assertEquals("value1", redisMap.remove("key1")),
                () -> assertTrue(redisMap.isEmpty())
        );
    }

    @Test
    void testContainsMethods() {
        redisMap.put("key1", "value1");

        assertAll(
                () -> assertTrue(redisMap.containsKey("key1")),
                () -> assertFalse(redisMap.containsKey("none")),
                () -> assertTrue(redisMap.containsValue("value1")),
                () -> assertFalse(redisMap.containsValue("none"))
        );
    }

    @Test
    void testPutAll() {
        Map<String, String> data = Map.of(
                "key1", "value1",
                "key2", "value2",
                "key3", "value3"
        );

        redisMap.putAll(data);

        assertAll(
                () -> assertEquals(3, redisMap.size()),
                () -> assertEquals(3, redisMap.size()),
                () -> assertTrue(redisMap.entrySet().containsAll(data.entrySet()))
        );
    }


    @Test
    void testClear() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        redisMap.clear();

        assertAll(
                () -> assertEquals(0, redisMap.size()),
                () -> assertTrue(redisMap.isEmpty()),
                () -> assertFalse(jedis.exists("test:map"))
        );
    }

}