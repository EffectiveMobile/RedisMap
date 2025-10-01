package org.redis;

import com.redis.testcontainers.RedisContainer;
import org.junit.jupiter.api.*;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import redis.clients.jedis.Jedis;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Testcontainers
@SuppressWarnings("ConstantValue")
public class RedisMapTest {
    @Container
    private static final RedisContainer redisContainer = new RedisContainer(
            RedisContainer.DEFAULT_IMAGE_NAME.withTag("8.2.1")
    );

    private static Jedis jedis;
    private static final String TEST_MAP_KEY = "test:redis:map";

    private RedisMap redisMap;

    @BeforeAll
    static void setUpAll() {
        String redisUri =  redisContainer.getRedisURI();
        jedis = new Jedis(redisUri);
    }

    @BeforeEach
    void setUp() {
        redisMap = new RedisMap(jedis, TEST_MAP_KEY);
        redisMap.destroyForTesting();
    }

    @AfterAll
    static void tearDownAll() {
        jedis.close();
    }

    @Test
    @DisplayName("get должен возвращать null, если key не String")
    void getShouldReturnNull_whenKeyIsNotString() {
        // Act & Assert
        assertThat(redisMap.get(null)).isNull();
    }

    @Test
    @DisplayName("put должен выбрасывать NPE, если key null")
    void putShouldThrowNPE_whenKeyIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> redisMap.put(null, "value"))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("key cannot be null");
    }

    @Test
    @DisplayName("put должен выбрасывать NPE, если value null")
    void putShouldThrowNPE_whenValueIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> redisMap.put("key", null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("value cannot be null");
    }

    @Test
    @DisplayName("Должен класть и получать значение")
    void shouldPutAndGetValue() {
        // Act
        redisMap.put("key1", "value1");
        String retrievedValue = redisMap.get("key1");

        // Assert
        assertThat(retrievedValue).isEqualTo("value1");
    }


    @Test
    @DisplayName("put должен возвращать предыдущее значение")
    void putShouldReturnPreviousValue() {
        // Arrange
        redisMap.put("key1", "value1");

        // Act
        String previousValue = redisMap.put("key1", "newValue");

        // Assert
        assertThat(previousValue).isEqualTo("value1");
        assertThat(redisMap.get("key1")).isEqualTo("newValue");
    }

    @Test
    @DisplayName("Должен корректно считать размер и проверять на пустоту")
    void shouldCorrectlyCalculateSizeAndIsEmpty() {
        // Arrange & Assert
        assertThat(redisMap.isEmpty()).isTrue();
        assertThat(redisMap.size()).isZero();

        // Act
        redisMap.put("key1", "value1");

        // Assert
        assertThat(redisMap.isEmpty()).isFalse();
        assertThat(redisMap.size()).isEqualTo(1);
    }

    @Test
    @DisplayName("containsKey должен возвращать false, если key не String")
    void containsKeyShouldReturnFalse_whenKeyIsNotString() {
        // Act & Assert
        assertThat(redisMap.containsKey(null)).isFalse();
    }

    @Test
    @DisplayName("containsValue должен возвращать false, если value не String")
    void containsValueShouldReturnFalse_whenValueIsNotString() {
        // Act & Assert
        assertThat(redisMap.containsValue(null)).isFalse();
    }

    @Test
    @DisplayName("Должен проверять наличие ключа и значения")
    void shouldCheckContainsKeyAndValue() {
        // Arrange
        redisMap.put("key1", "value1");

        // Assert
        assertThat(redisMap.containsKey("key1")).isTrue();
        assertThat(redisMap.containsKey("non-existent-key")).isFalse();

        assertThat(redisMap.containsValue("value1")).isTrue();
        assertThat(redisMap.containsValue("non-existent-value")).isFalse();
    }

    @Test
    @DisplayName("remove должен возвращать null, если key не String")
    void removeShouldReturnNull_whenKeyIsNotString() {
        // Act & Assert
        assertThat(redisMap.remove(null)).isNull();
    }

    @Test
    @DisplayName("remove должен возвращать null, если для key нет сопоставления")
    void removeShouldReturnNull_whenKeyDoesNotExist() {
        // Act & Assert
        assertThat(redisMap.remove("key")).isNull();
    }

    @Test
    @DisplayName("Должен удалять элемент и возвращать его значение")
    void shouldRemoveElementAndReturnValue() {
        // Arrange
        redisMap.put("key1", "value1");

        // Act
        String removedValue = redisMap.remove("key1");

        // Assert
        assertThat(removedValue).isEqualTo("value1");
        assertThat(redisMap.size()).isZero();
        assertThat(redisMap.isEmpty()).isTrue();
        assertThat(redisMap.containsKey("key1")).isFalse();
        assertThat(redisMap.containsValue("value1")).isFalse();
    }

    @Test
    @DisplayName("putAll должен добавлять все элементы из другой Map")
    void shouldPutAllElementsFromOtherMap() {
        // Arrange
        Map<String, String> map = Map.of(
                "key1", "value1",
                "key2", "value2",
                "key3", "value3"
        );

        // Act
        redisMap.putAll(map);

        // Assert
        assertThat(redisMap.size()).isEqualTo(3);
        assertThat(redisMap.entrySet()).containsAll(map.entrySet());
    }

    @Test
    @DisplayName("putAll должен выбрасывать NPE, если m null")
    void putAllShouldThrowNPE_whenMIsNull() {
        // Act & Assert
        assertThatThrownBy(() -> redisMap.putAll(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("m cannot be null");
    }

    @Test
    @DisplayName("putAll должен выбрасывать NPE, если в m есть null ключ")
    void putAllShouldThrowNPE_whenMContainsNullKey() {
        // Arrange
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put(null, "value2");

        // Act & Assert
        assertThatThrownBy(() -> redisMap.putAll(map))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("key in m cannot be null");
        assertThat(redisMap.isEmpty()).isTrue(); // check for atomicity
    }

    @Test
    @DisplayName("putAll должен выбрасывать NPE, если в m есть null значение")
    void putAllShouldThrowNPE_whenMContainsNullValue() {
        // Arrange
        Map<String, String> map = new HashMap<>();
        map.put("key1", "value1");
        map.put("key2", null);

        // Act & Assert
        assertThatThrownBy(() -> redisMap.putAll(map))
                .isInstanceOf(NullPointerException.class)
                .hasMessage("value in m cannot be null");
        assertThat(redisMap.isEmpty()).isTrue(); // check for atomicity
    }

    @Test
    @DisplayName("putAll не должен ничего делать, если m.isEmpty()")
    void putAllShouldDoNothing_whenMIsEmpty() {
        // Arrange
        Map<String, String> map = Collections.emptyMap();
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        // Act
        redisMap.putAll(map);

        // Assert
        assertThat(redisMap.size()).isEqualTo(2);
    }

    @Test
    @DisplayName("Должен очищать всю RedisMap")
    void shouldClearMap() {
        // Arrange
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        // Act
        redisMap.clear();

        // Assert
        assertThat(redisMap.isEmpty()).isTrue();
    }

    @Test
    @DisplayName("Должен возвращать корректный keySet")
    void shouldReturnCorrectKeySet() {
        // Arrange
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        // Act
        Set<String> keySet = redisMap.keySet();

        // Assert
        assertThat(keySet).containsExactlyInAnyOrder("key1", "key2");
    }

    @Test
    @DisplayName("Должен возвращать корректный values")
    void shouldReturnCorrectValues() {
        // Arrange
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");
        redisMap.put("key3", "value1");

        // Act
        Collection<String> values = redisMap.values();

        // Assert
        assertThat(values).containsExactlyInAnyOrder("value1", "value2", "value1");
    }

    @Test
    @DisplayName("Должен возвращать корректный entrySet")
    void shouldReturnCorrectEntrySet() {
        // Arrange
        redisMap.put("key1", "value1");
        redisMap.put("key2", "value2");

        // Act
        Set<Map.Entry<String, String>> entrySet = redisMap.entrySet();

        // Assert
        assertThat(entrySet).containsExactlyInAnyOrder(
                Map.entry("key1", "value1"),
                Map.entry("key2", "value2")
        );
    }
}
