package org.redis.service;

import redis.clients.jedis.JedisPooled;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class JedisProducer {
    private static final String REDIS_PROPERTIES_FILE = "redis.properties";


    public JedisPooled createJedisClient() {
        Properties properties = new Properties();

        try (InputStream resourceStream = getClass().getClassLoader().getResourceAsStream(REDIS_PROPERTIES_FILE)) {
            if (resourceStream == null) {
                throw new RuntimeException("Файл конфигурации " + REDIS_PROPERTIES_FILE + " не найден");
            }
            properties.load(resourceStream);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить конфигурацию Redis", e);
        }

        String host = properties.getProperty("redis.host");
        String portStr = properties.getProperty("redis.port");

        int port;
        try {
            port = Integer.parseInt(portStr);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid Redis port format: " + portStr, e);
        }

        return new JedisPooled(host, port);
    }
}
