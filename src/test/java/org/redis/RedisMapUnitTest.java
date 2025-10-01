package org.redis;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import redis.clients.jedis.Jedis;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class RedisMapUnitTest {
    private static final String TEST_MAP_KEY = "test:redis:map";

    @Mock
    private Jedis jedisMock;

    private RedisMap redisMap;

    @Test
    @DisplayName("Size должен выбрасывать IllegalStateException, если реальный размер превышает Integer.MAX_VALUE")
    void sizeShouldThrowISE_whenRealSizeExceedsIntegerMaxValue() {
        // Arrange
        long exceedingSize = (long) Integer.MAX_VALUE + 1;
        when(jedisMock.hlen(TEST_MAP_KEY)).thenReturn(exceedingSize);
        redisMap = new RedisMap(jedisMock, TEST_MAP_KEY);

        // Act & Assert
        assertThatThrownBy(() -> redisMap.size())
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("RedisMap size exceeds Integer.MAX_VALUE: " + exceedingSize);
    }
}
