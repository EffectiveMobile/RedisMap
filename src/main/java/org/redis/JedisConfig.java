package org.redis;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class JedisConfig {
    private final JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
    private final JedisPool jedisPool;

    public JedisConfig() {
        jedisPool = new JedisPool(jedisPoolConfig, "localhost", 6379);
    }

    public JedisPoolConfig getJedisPoolConfig() {
        return jedisPoolConfig;
    }


    public JedisPool getJedisPool() {
        return jedisPool;
    }

}
