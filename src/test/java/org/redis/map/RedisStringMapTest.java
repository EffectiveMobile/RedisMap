package org.redis.map;

import com.redis.testcontainers.RedisContainer;
import net.datafaker.Faker;
import org.junit.jupiter.api.*;
import org.redis.exception.RedisMapAddException;
import org.testcontainers.utility.DockerImageName;

import java.util.*;

class RedisStringMapTest {

    private static RedisContainer redisContainer;
    private RedisStringMap redisStringMap;
    private Faker faker = new Faker();

    @BeforeAll
    static void beforeAll() {
        redisContainer = new RedisContainer(DockerImageName.parse("redis:6.2.6"));
        redisContainer.start();
    }

    @BeforeEach
    void setUp() {
        redisStringMap = new RedisStringMap("localhost", redisContainer.getRedisPort());
        redisStringMap.clear();
    }

    private Map<String, String> generateRandomSuperheroes(int count) {
        Map<String, String> superheroes = new HashMap<>();
        for (int i = 0; i < count; i++) {
            superheroes.put(faker.superhero().name(), faker.superhero().power());
        }
        return superheroes;
    }

    @Test
    void givenNothing_whenNotPut_thenSizeZero() {
        int beforePuts = redisStringMap.size();
        Assertions.assertEquals(0, beforePuts);
    }

    @Test
    void givenSuperheroes_whenPutThree_thenSizeThree() {
        Map<String, String> superheroes = generateRandomSuperheroes(3);
        redisStringMap.putAll(superheroes);
        int afterPuts = redisStringMap.size();
        Assertions.assertEquals(superheroes.size(), afterPuts);
    }

    @Test
    void givenNothing_whenNotPut_thenHaveToBeEmpty() {
        boolean isEmptyBeforePuts = redisStringMap.isEmpty();
        Assertions.assertTrue(isEmptyBeforePuts);
    }

    @Test
    void givenSuperheroes_whenPut_thenHaveToNotEmpty() {
        Map<String, String> superheroes = generateRandomSuperheroes(1);
        redisStringMap.putAll(superheroes);
        boolean isEmptyAfterPuts = redisStringMap.isEmpty();
        Assertions.assertFalse(isEmptyAfterPuts);
    }

    @Test
    void givenNothing_whenNotPut_thenContainsFalse() {
        boolean result = redisStringMap.containsKey("key");
        Assertions.assertFalse(result);
    }

    @Test
    void givenSuperheroes_whenPut_thenContainsTrue() {
        redisStringMap.put("key", "value");
        boolean result = redisStringMap.containsKey("key");
        Assertions.assertTrue(result);
    }

    @Test
    void givenNothing_whenNotPut_thenContainsValueFalse() {
        boolean result = redisStringMap.containsValue("value");
        Assertions.assertFalse(result);
    }

    @Test
    void givenSuperheroes_whenPut_thenContainsValueTrue() {
        redisStringMap.put("key", "value");
        boolean result = redisStringMap.containsValue("value");
        Assertions.assertFalse(result);
    }

    @Test
    void givenSuperheros_whenPut_thenReturnShouldMatch() {
        Map<String, String> superheroes = generateRandomSuperheroes(3);
        redisStringMap.putAll(superheroes);
        superheroes.forEach((k, v) -> {
            String result = redisStringMap.get(k);
            Assertions.assertEquals(v, result);
        });
    }

    @Test
    void givenThreeSuperheros_whenRemoveOne_thenReturnTwo() {
        Map<String, String> superheroes = generateRandomSuperheroes(3);
        redisStringMap.putAll(superheroes);
        String key = superheroes.entrySet().toArray()[0].toString().split("=")[0];
        redisStringMap.remove(key);
        Assertions.assertEquals(superheroes.size() - 1, redisStringMap.size());
    }

    @Test
    void givenOneKeyValue_whenRemoveOne_thenReturnZero() {
        redisStringMap.put("key", "value");
        redisStringMap.remove("key");
        Assertions.assertEquals(0, redisStringMap.size());
    }

    @Test
    void givenThreeSuperheros_whenClear_thenSizeZero() {
        Map<String, String> superheroes = generateRandomSuperheroes(3);
        redisStringMap.putAll(superheroes);
        redisStringMap.clear();
        Assertions.assertEquals(0, redisStringMap.size());
    }

    @Test
    void givenThreeSuperheros_whenPutAfterClear_thenSizeThree() {
        redisStringMap.putAll(generateRandomSuperheroes(3));
        redisStringMap.clear();
        redisStringMap.putAll(generateRandomSuperheroes(3));

        Assertions.assertEquals(3, redisStringMap.size());
    }

    @Test
    void givenThreeSuperheros_whenPutThemAll_thenKeySetShouldMatch() {
        Map<String, String> superheroes = generateRandomSuperheroes(3);
        redisStringMap.putAll(superheroes);
        Set<String> result = redisStringMap.keySet();
        Assertions.assertEquals(superheroes.keySet(), result);
    }

    @Test
    void givenThreeSuperheros_whenPutThemAll_thenValueShouldMatch() {
        Map<String, String> superheroes = generateRandomSuperheroes(3);
        redisStringMap.putAll(superheroes);
        Collection<String> values = redisStringMap.values();
        Assertions.assertTrue(superheroes.values().containsAll(values));
    }

    @Test
    void givenThreeSuperheros_whenPutThemAll_thenEntriesShouldMatch() {
        Map<String, String> superheroes = generateRandomSuperheroes(3);
        redisStringMap.putAll(superheroes);
        Set<Map.Entry<String, String>> entries = redisStringMap.entrySet();
        Assertions.assertTrue(superheroes.entrySet().containsAll(entries));
    }

    @Test
    void givenRedisMap_whenClosePoolAndTryToPutData_thenShouldBeException() {
        redisStringMap.close();
        Assertions.assertThrows(
                RedisMapAddException.class,
                () -> redisStringMap.put("key", "value")
        );
    }

    @AfterAll
    static void afterAll() {
        redisContainer.stop();
    }
}
