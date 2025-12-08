package org.redis;

import org.junit.jupiter.api.*;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import redis.clients.jedis.JedisPool;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@DisplayName("RedisMap тесты")
class RedisMapTest {

    @Container
    private static final GenericContainer<?> REDIS_CONTAINER =
            new GenericContainer<>("redis:8-alpine")
                    .withExposedPorts(6379);

    private static JedisPool jedisPool;
    private RedisMap redisMap;

    @BeforeAll
    static void beforeAll() {
        String redisHost = REDIS_CONTAINER.getHost();
        int redisPort = REDIS_CONTAINER.getMappedPort(6379);
        jedisPool = new JedisPool(redisHost, redisPort);
    }

    @AfterAll
    static void afterAll() {
        if (jedisPool != null) {
            jedisPool.close();
        }
    }

    @BeforeEach
    void setUp() {
        String redisHost = REDIS_CONTAINER.getHost();
        int redisPort = REDIS_CONTAINER.getMappedPort(6379);
        redisMap = new RedisMap(redisHost, redisPort);

        try (var connection = jedisPool.getResource()) {
            connection.flushAll();
        }
    }

    @AfterEach
    void tearDown() {
        redisMap.close();
    }

    @Test
    @DisplayName("Создание мапы с уникальным ID")
    void constructor_createsMapWithUniqueId() {
        RedisMap map1 = new RedisMap(REDIS_CONTAINER.getHost(), REDIS_CONTAINER.getMappedPort(6379));
        RedisMap map2 = new RedisMap(REDIS_CONTAINER.getHost(), REDIS_CONTAINER.getMappedPort(6379));

        assertThat(map1).isNotNull();
        assertThat(map2).isNotNull();

        map1.put("key", "value1");
        map2.put("key", "value2");

        assertThat(map1.get("key")).isEqualTo("value1");
        assertThat(map2.get("key")).isEqualTo("value2");

        map1.close();
        map2.close();
    }

    @Test
    @DisplayName("Добавление и получение элемента")
    void putAndGet_returnsCorrectValue() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        assertThat(redisMap.get("key1")).isEqualTo("value1");
        assertThat(redisMap.get("key2")).isEqualTo("value2");
    }

    @Test
    @DisplayName("Перезапись существующего ключа")
    void put_existingKey_returnsPreviousValue() {
        String previousValue = redisMap.put("key", "value1");
        assertThat(previousValue).isNull();

        previousValue = redisMap.put("key", "value2");
        assertThat(previousValue).isEqualTo("value1");
        assertThat(redisMap.get("key")).isEqualTo("value2");
    }

    @Test
    @DisplayName("Получение размера мапы")
    void size_returnsCorrectCount() {
        assertThat(redisMap.size()).isZero();

        redisMap.put("key1", "value1");
        assertThat(redisMap.size()).isEqualTo(1);

        redisMap.put("key2", "value2");
        assertThat(redisMap.size()).isEqualTo(2);

        redisMap.remove("key1");
        assertThat(redisMap.size()).isEqualTo(1);
    }

    @Test
    @DisplayName("Проверка на пустую мапу")
    void isEmpty_returnsCorrectState() {
        assertThat(redisMap.isEmpty()).isTrue();

        redisMap.put("key", "value");
        assertThat(redisMap.isEmpty()).isFalse();

        redisMap.remove("key");
        assertThat(redisMap.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Проверка наличия ключа")
    void containsKey_returnsTrueForExistingKey() {
        assertThat(redisMap.containsKey("key")).isFalse();

        redisMap.put("key", "value");
        assertThat(redisMap.containsKey("key")).isTrue();

        assertThat(redisMap.containsKey("nonexistent")).isFalse();
    }

    @Test
    @DisplayName("Проверка наличия значения")
    void containsValue_returnsTrueForExistingValue() {
        assertThat(redisMap.containsValue("value")).isFalse();

        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        redisMap.put("key3", "value1");

        assertThat(redisMap.containsValue("value1")).isTrue();
        assertThat(redisMap.containsValue("value2")).isTrue();
        assertThat(redisMap.containsValue("nonexistent")).isFalse();
    }

    @Test
    @DisplayName("Удаление элемента")
    void remove_returnsPreviousValue() {
        redisMap.put("key", "value");

        String removed = redisMap.remove("key");
        assertThat(removed).isEqualTo("value");
        assertThat(redisMap.get("key")).isNull();
        assertThat(redisMap.containsKey("key")).isFalse();
    }

    @Test
    @DisplayName("Удаление несуществующего элемента")
    void remove_nonexistentKey_returnsNull() {
        String removed = redisMap.remove("nonexistent");
        assertThat(removed).isNull();
    }

    @Test
    @DisplayName("Добавление всех элементов из другой мапы")
    void putAll_addsAllEntries() {
        Map<String, String> sourceMap = Map.of(
                "key1", "value1",
                "key2", "value2",
                "key3", "value3"
        );

        redisMap.putAll(sourceMap);

        assertThat(redisMap.size()).isEqualTo(3);
        assertThat(redisMap.get("key1")).isEqualTo("value1");
        assertThat(redisMap.get("key2")).isEqualTo("value2");
        assertThat(redisMap.get("key3")).isEqualTo("value3");
    }

    @Test
    @DisplayName("Очистка мапы")
    void clear_removesAllEntries() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        redisMap.clear();

        assertThat(redisMap.size()).isZero();
        assertThat(redisMap.isEmpty()).isTrue();
        assertThat(redisMap.containsKey("key1")).isFalse();
        assertThat(redisMap.containsKey("key2")).isFalse();
    }

    @Test
    @DisplayName("Получение всех ключей")
    void keySet_returnsAllKeys() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        redisMap.put("key3", "value3");

        Set<String> keys = redisMap.keySet();

        assertThat(keys).hasSize(3);
        assertThat(keys).containsExactlyInAnyOrder("key1", "key2", "key3");
    }

    @Test
    @DisplayName("Получение всех значений")
    void values_returnsAllValues() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        redisMap.put("key3", "value1");

        Collection<String> values = redisMap.values();

        assertThat(values).hasSize(3);
        assertThat(values).containsExactlyInAnyOrder("value1", "value2", "value1");
    }

    @Test
    @DisplayName("Получение всех записей")
    void entrySet_returnsAllEntries() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        Set<Map.Entry<String, String>> entries = redisMap.entrySet();

        assertThat(entries).hasSize(2);

        Map<String, String> resultMap = new HashMap<>();
        for (Map.Entry<String, String> entry : entries) {
            resultMap.put(entry.getKey(), entry.getValue());
        }

        assertThat(resultMap).containsEntry("key1", "value1");
        assertThat(resultMap).containsEntry("key2", "value2");
    }

    @Test
    @DisplayName("Закрытие очищает данные")
    void close_clearsMapData() {
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        redisMap.close();

        // Создаем новую мапу, но она не должна видеть данные
        String redisHost = REDIS_CONTAINER.getHost();
        int redisPort = REDIS_CONTAINER.getMappedPort(6379);
        RedisMap newMap = new RedisMap(redisHost, redisPort);

        assertThat(newMap.isEmpty()).isTrue();

        newMap.close();
    }

    @Test
    @DisplayName("Использование нестрокового ключа вызывает исключение")
    void nonStringKey_throwsIllegalArgumentException() {
        assertThatThrownBy(() -> redisMap.containsKey(123))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> redisMap.get(123))
                .isInstanceOf(IllegalArgumentException.class);

        assertThatThrownBy(() -> redisMap.remove(123))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Несколько независимых мап не мешают друг другу")
    void multipleMaps_areIndependent() {
        RedisMap map1 = new RedisMap(REDIS_CONTAINER.getHost(), REDIS_CONTAINER.getMappedPort(6379));
        RedisMap map2 = new RedisMap(REDIS_CONTAINER.getHost(), REDIS_CONTAINER.getMappedPort(6379));

        map1.put("key", "value1");
        map2.put("key", "value2");

        assertThat(map1.get("key")).isEqualTo("value1");
        assertThat(map2.get("key")).isEqualTo("value2");

        assertThat(map1.size()).isEqualTo(1);
        assertThat(map2.size()).isEqualTo(1);

        map1.close();
        map2.close();
    }

    @Test
    @DisplayName("Тест с null значениями выбрасывает исключение")
    void nullValues_areSupported() {
        assertThatThrownBy(() -> redisMap.put("key", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

}