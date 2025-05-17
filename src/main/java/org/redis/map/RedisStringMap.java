package org.redis.map;

import org.redis.exception.*;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.io.Closeable;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Реализация Map позволяющая взаимодействовать с базой данных Redis
 * author Астонский Шпион
 */
public class RedisStringMap implements Map<String, String>, Closeable {

    private final JedisPoolConfig poolConfig = new JedisPoolConfig();
    private JedisPool pool;

    {
        poolConfig.setMaxTotal(128);
        poolConfig.setMaxIdle(128);
        poolConfig.setMinIdle(16);
        poolConfig.setTestOnBorrow(true);
        poolConfig.setTestOnReturn(true);
        poolConfig.setTestWhileIdle(true);
        poolConfig.setMaxWait(Duration.of(10000, ChronoUnit.MILLIS));
    }

    public RedisStringMap(JedisPoolConfig poolConfig, String redisHost, int redisPort, String redisUser, String redisPassword) {
        pool = new JedisPool(poolConfig, redisHost, redisPort, redisUser, redisPassword);
    }

    public RedisStringMap(String redisHost, int redisPort, String redisUser, String redisPassword) {
        pool = new JedisPool(poolConfig, redisHost, redisPort, redisUser, redisPassword);
    }

    public RedisStringMap(String redisHost, int redisPort) {
        pool = new JedisPool(poolConfig, redisHost, redisPort);
    }

    @Override
    public int size() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*").size();
        } catch (Exception e) {
            throw new RedisMapSizeException("Error getting size from Redis for map", e);
        }
    }

    @Override
    public boolean isEmpty() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*").isEmpty();
        } catch (Exception e) {
            throw new RedisMapEmptyException("Error checking size of map", e);
        }
    }

    @Override
    public boolean containsKey(Object key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.exists(key.toString());
        } catch (Exception e) {
            throw new RedisMapContainsException("Error checking contain key: " + key, e);
        }
    }

    @Override
    public boolean containsValue(Object value) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*").contains(value.toString());
        } catch (Exception e) {
            throw new RedisMapContainsException("Error checking contain value: " + value, e);
        }
    }

    @Override
    public String get(Object key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.get(key.toString());
        } catch (Exception e) {
            throw new RedisMapGetException("Error getting value by key: " + key.toString(), e);
        }
    }

    @Override
    public String put(String key, String value) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.set(key, value);
        } catch (Exception e) {
            throw new RedisMapAddException(String.format("Error add with key:value -> %s:%s", key, value), e);
        }
    }

    @Override
    public String remove(Object key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.getDel(key.toString());
        } catch (Exception e) {
            throw new RedisMapRemoveException("Error remove by key " + key, e);
        }
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> map) {
        try (Jedis jedis = pool.getResource()) {
            map.forEach(jedis::set);
        } catch (Exception e) {
            throw new RedisMapAddException("Error adding from another map", e);
        }
    }

    @Override
    public void clear() {
        try (Jedis jedis = pool.getResource()) {
            jedis.flushDB();
        } catch (Exception e) {
            throw new RedisMapClearException("Error clear all data", e);
        }
    }

    @Override
    public Set<String> keySet() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*");
        } catch (Exception e) {
            throw new RedisMapGetException("Error for getting keys", e);
        }
    }

    @Override
    public Collection<String> values() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*").stream()
                    .map(jedis::get)
                    .toList();
        } catch (Exception e) {
            throw new RedisMapGetException("Error for getting keys", e);
        }
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.hgetAll("*").entrySet();
        } catch (Exception e) {
            throw new RedisMapGetException("Error for getting keys", e);
        }
    }

    @Override
    public void close() {
        synchronized (RedisStringMap.class) {
            if (pool != null && !pool.isClosed()) {
                pool.close();
                pool = null;
            }
        }
    }
}
