package org.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;

import java.util.*;

/**
 * Реализация интерфейса {@link Map} на основе Redis с использованием библиотеки Jedis.
 * Хранит пары ключ-значение как строки в Redis с указанным префиксом.
 * Все ключи Redis начинаются с {@code keyPrefix}.
 * <p>
 * Например, если {@code keyPrefix = "map:"}, то ключ {@code "user"} будет сохранён как {@code "map:user"}.
 */
public class RedisMap implements Map<String, String> {

    /**
     * Символ подстановки Redis для получения всех ключей с указанным префиксом.
     */
    private static final String ALL_ALIAS = "*";

    private final JedisPool jedisPool;
    private final String keyPrefix;

    /**
     * Создаёт новый RedisMap с указанным пулом соединений и префиксом ключей.
     *
     * @param jedisPool пул соединений Jedis
     * @param keyPrefix префикс, добавляемый ко всем ключам в Redis
     */
    public RedisMap(JedisPool jedisPool, String keyPrefix) {
        this.jedisPool = jedisPool;
        this.keyPrefix = keyPrefix;
    }

    /**
     * @return количество элементов (ключей) с данным префиксом в Redis
     */
    @Override
    public int size() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            return keys.size();
        }
    }

    /**
     * @return {@code true}, если Redis не содержит ни одного ключа с данным префиксом
     */
    @Override
    public boolean isEmpty() {
        return size() == 0;
    }

    /**
     * Проверяет наличие ключа в Redis.
     *
     * @param key ключ для проверки
     * @return {@code true}, если ключ существует
     */
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof String)) {
            return false;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.exists(keyPrefix + key);
        }
    }

    /**
     * Проверяет наличие значения среди всех значений с заданным префиксом.
     *
     * @param value значение для поиска
     * @return {@code true}, если значение найдено
     */
    @Override
    public boolean containsValue(Object value) {
        if (!(value instanceof String)) {
            return false;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            for (String key : keys) {
                String redisValue = jedis.get(key);
                if (Objects.equals(value, redisValue)) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * Возвращает значение по ключу.
     *
     * @param key ключ
     * @return значение или {@code null}, если ключ не найден
     */
    @Override
    public String get(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            return jedis.get(keyPrefix + key);
        }
    }

    /**
     * Сохраняет ключ и значение в Redis, перезаписывая старое значение, если оно было.
     *
     * @param key   ключ
     * @param value значение
     * @return старое значение или {@code null}, если ключ не существовал
     */
    @Override
    public String put(String key, String value) {
        try (Jedis jedis = jedisPool.getResource()) {
            String fullKey = keyPrefix + key;
            String oldValue = jedis.get(fullKey);
            jedis.set(fullKey, value);
            return oldValue;
        }
    }

    /**
     * Удаляет ключ из Redis.
     *
     * @param key ключ для удаления
     * @return старое значение или {@code null}, если ключ не существовал
     */
    @Override
    public String remove(Object key) {
        if (!(key instanceof String)) {
            return null;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            String fullKey = keyPrefix + key;
            String oldValue = jedis.get(fullKey);
            jedis.del(fullKey);
            return oldValue;
        }
    }

    /**
     * Добавляет все пары ключ-значение из другой карты в Redis, перезаписывая существующие ключи.
     *
     * @param m карта с данными для вставки
     */
    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        if (m == null || m.isEmpty()) {
            return;
        }
        try (Jedis jedis = jedisPool.getResource()) {
            for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
                jedis.set(keyPrefix + entry.getKey(), entry.getValue());
            }
        }
    }

    /**
     * Удаляет все ключи с указанным префиксом из Redis.
     */
    @Override
    public void clear() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            if (!keys.isEmpty()) {
                jedis.del(keys.toArray(new String[0]));
            }
        }
    }

    /**
     * @return множество всех ключей (без префикса) из Redis
     */
    @Override
    public Set<String> keySet() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            Set<String> result = new HashSet<>();
            for (String key : keys) {
                result.add(key.substring(keyPrefix.length()));
            }
            return result;
        }
    }

    /**
     * @return коллекция всех значений из Redis, соответствующих ключам с префиксом
     */
    @Override
    public Collection<String> values() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            List<String> values = new ArrayList<>();
            for (String key : keys) {
                String value = jedis.get(key);
                if (value != null) {
                    values.add(value);
                }
            }
            return values;
        }
    }

    /**
     * @return множество всех пар ключ-значение из Redis, где ключи обрезаны от префикса
     */
    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = jedisPool.getResource()) {
            Set<String> keys = jedis.keys(keyPrefix + ALL_ALIAS);
            Set<Entry<String, String>> entrySet = new HashSet<>();
            for (String fullKey : keys) {
                String key = fullKey.substring(keyPrefix.length());
                String value = jedis.get(fullKey);
                if (value != null) {
                    entrySet.add(new AbstractMap.SimpleEntry<>(key, value));
                }
            }
            return entrySet;
        }
    }
}
