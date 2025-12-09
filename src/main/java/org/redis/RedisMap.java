package org.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Имплементация интерфейса Map работающая через Redis.
 * AutoCloseable для очистки Redis после удаления объекта в java, чтобы не оставлять мусор.
 */
public class RedisMap implements Map<String, String>, AutoCloseable {

    private static final String DEFAULT_URL = "localhost";
    private static final int DEFAULT_PORT = 6379;
    private final JedisPool jedisPool;
    private final String mapId;

    /**
     * Конструктор, присваивает уникальный UUID в mapId при создании. Для идентификации этого объекта Map в Redis
     */
    public RedisMap() {
        jedisPool = new JedisPool(DEFAULT_URL, DEFAULT_PORT);
        mapId = UUID.randomUUID().toString();
    }

    /**
     * Конструктор, присваивает уникальный UUID в mapId при создании. Для идентификации этого объекта Map в Redis
     */
    public RedisMap(String redisUrl, int redisPort) {
        jedisPool = new JedisPool(redisUrl, redisPort);
        mapId = UUID.randomUUID().toString();
    }

    /**
     * Метод для получения соединения с Jedis. Необходимо закрвать после окончания работы.
     *
     * @return Соединение Jedis
     */
    private Jedis getJedis() {
        return jedisPool.getResource();
    }

    /**
     * Метод для приведения key к String. Выбрасывает исключение если не удалось
     *
     * @param key объект для приведения
     * @return строка
     */
    private String getStringKey(Object key) {
        if (key instanceof String stringKey) {
            return stringKey;
        } else {
            throw new IllegalArgumentException("Key must be a String object");
        }
    }

    @Override
    public int size() {
        try (Jedis jedis = getJedis()) {
            return (int) jedis.hlen(mapId);
        }
    }

    @Override
    public boolean isEmpty() {
        try (Jedis jedis = getJedis()) {
            return jedis.hlen(mapId) == 0;
        }
    }

    @Override
    public boolean containsKey(Object key) {
        try (Jedis jedis = getJedis()) {
            return jedis.hexists(mapId, getStringKey(key));
        }
    }

    @Override
    public boolean containsValue(Object value) {
        return values().contains(getStringKey(value));
    }

    @Override
    public String get(Object key) {
        try (Jedis jedis = getJedis()) {
            return jedis.hget(mapId, getStringKey(key));
        }
    }

    @Override
    public String put(String key, String value) {
        try (Jedis jedis = getJedis()) {
            String prev = jedis.hget(mapId, key);
            jedis.hset(mapId, key, value);
            return prev;
        }
    }

    @Override
    public String remove(Object key) {
        try (Jedis jedis = getJedis()) {
            var keyString = getStringKey(key);
            var prev = jedis.hget(mapId, keyString);
            jedis.hdel(mapId, keyString);
            return prev;
        }
    }

    //String это final класс поэтому должно быть безопасно.
    @SuppressWarnings("unchecked")
    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        try (Jedis jedis = getJedis()) {
            jedis.hset(mapId, (Map<String, String>) m);
        }
    }

    @Override
    public void clear() {
        try (Jedis jedis = getJedis()) {
            jedis.del(mapId);
        }
    }

    @Override
    public Set<String> keySet() {
        try (Jedis jedis = getJedis()) {
            return jedis.hkeys(mapId);
        }
    }

    @Override
    public Collection<String> values() {
        try (Jedis jedis = getJedis()) {
            return jedis.hvals(mapId);
        }
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = getJedis()) {
            return jedis.hgetAll(mapId).entrySet();
        }
    }

    /**
     * Закрывает ресурс, очищает все данные из Redis чтобы не оставлять мусора.
     */
    @Override
    public void close() {
        clear();
    }
}
