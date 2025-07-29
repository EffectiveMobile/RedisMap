package org.redis.service;

import redis.clients.jedis.JedisPooled;

import java.io.InputStream;
import java.util.Properties;

public class JedisProducer {

    public JedisPooled getJedis() {

        try (InputStream input = JedisProducer.class.getClassLoader()
                .getResourceAsStream("redis.properties")) {
            Properties prop = new Properties();
            prop.load(input);

            return new JedisPooled(
                    prop.getProperty("redis.host"),
                    Integer.parseInt(prop.getProperty("redis.port")));

        } catch (Exception e) {
            throw new RuntimeException("Ошибка инициализации Redis", e);
        }
    }

}



