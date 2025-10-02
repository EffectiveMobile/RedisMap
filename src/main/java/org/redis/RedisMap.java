package org.redis;

import org.jetbrains.annotations.NotNull;
import redis.clients.jedis.Jedis;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Реализация интерфейса Map для хранения данных в Redis.
 * Класс предоставляет доступ к хеш-структуре Redis как к стандартной Java Map.
 *
 * @author Andrei Bronskii
 * @email andrei.bronskijj@mail.ru
 * @version 1.0
 */
public class RedisMap implements Map<String, String> {

    /**
     * Клиент Redis для подключения к серверу
     */
    Jedis jedis = new Jedis("localhost", 6379);

    /**
     * Ключ хеш-структуры в Redis
     */
    String key;

    /**
     * Конструктор создает новую RedisMap с указанным ключом.
     *
     * @param key ключ для хеш-структуры в Redis (не может быть null)
     */
    public RedisMap(String key) {
        if (key != null) {
            this.key = key;
        }
    }

    /**
     * Возвращает количество полей в хеш-структуре.
     *
     * @return количество элементов в мапе
     */
    @Override
    public int size() {
        return (int) jedis.hlen(key);
    }

    /**
     * Проверяет, пуста ли хеш-структура.
     *
     * @return true если мап пуст, false в противном случае
     */
    @Override
    public boolean isEmpty() {
        return jedis.hlen(key) == 0;
    }

    /**
     * Проверяет наличие указанного ключа в хеш-структуре.
     *
     * @param key ключ для проверки
     * @return true если ключ существует, false в противном случае
     */
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof String)) {
            return false;
        }
        return jedis.hexists(this.key, (String) key);
    }

    /**
     * Проверяет наличие указанного значения в хеш-структуре.
     *
     * @param value значение для проверки
     * @return true если значение существует, false в противном случае
     */
    @Override
    public boolean containsValue(Object value) {
        if (!(value instanceof String)) {
            return false;
        }
        return jedis.hvals(key).contains(value);
    }

    /**
     * Возвращает значение по указанному ключу.
     *
     * @param objectKey ключ для поиска
     * @return значение соответствующее ключу или null если ключ не найден
     */
    @Override
    public String get(Object objectKey) {
        if (!(objectKey instanceof String)) {
            return null;
        }
        return jedis.hget(key, (String) objectKey);
    }

    /**
     * Добавляет или обновляет значение по указанному ключу.
     *
     * @param fieldKey ключ для добавления/обновления
     * @param value значение для установки
     * @return предыдущее значение или null если ключ не существовал
     * @throws RuntimeException если операция установки значения не удалась
     */
    @Override
    public String put(String fieldKey, String value) {
        String oldValue = jedis.hget(key, fieldKey);

        if (jedis.hset(key, fieldKey, value) == 1) {
            return null;
        } else if (jedis.hset(key, fieldKey, value) == 0) {
            return oldValue;
        }
        throw new RuntimeException("Failed to set value");
    }

    /**
     * Удаляет ключ и соответствующее значение из хеш-структуры.
     *
     * @param objectKey ключ для удаления
     * @return пустую строку если удаление успешно, или значение ключа если удаление не удалось
     */
    @Override
    public String remove(Object objectKey) {
        return jedis.hdel(key, (String) objectKey) == 1 ? "" : jedis.hget(this.key, (String) objectKey);
    }

    /**
     * Копирует все элементы из указанной мапы в текущую хеш-структуру.
     *
     * @param m мапа содержащая элементы для копирования
     */
    @Override
    public void putAll(@NotNull Map<? extends String, ? extends String> m) {
        for (String key : m.keySet()) {
            put(key, m.get(key));
        }
    }

    /**
     * Полностью очищает хеш-структуру.
     */
    @Override
    public void clear() {
        jedis.del(key);
    }

    /**
     * Возвращает множество всех ключей в хеш-структуре.
     *
     * @return множество ключей
     */
    @Override
    public @NotNull Set<String> keySet() {
        if (!jedis.hkeys(key).isEmpty()) {
            return jedis.hkeys(key);
        } else {
            return Set.of();
        }
    }

    /**
     * Возвращает коллекцию всех значений в хеш-структуре.
     *
     * @return коллекция значений
     */
    @Override
    public @NotNull Collection<String> values() {
        if (!jedis.hvals(key).isEmpty()) {
            return jedis.hvals(key);
        }
        return List.of();
    }

    /**
     * Возвращает множество всех пар ключ-значение в хеш-структуре.
     *
     * @return множество элементов Entry
     */
    @Override
    public @NotNull Set<Entry<String, String>> entrySet() {
        if (!jedis.hgetAll(key).isEmpty()) {
            return jedis.hgetAll(key).entrySet();
        }
        return Set.of();
    }
}