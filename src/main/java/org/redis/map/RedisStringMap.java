package org.redis.map;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.exceptions.JedisException;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Map;
import java.util.Set;

/**
 * Реализация Map позволяющая взаимодействовать с базой данных Redis
 * <br>
 * Работает только с Map<String, String>
 * @author Астонский Шпион
 */
public class RedisStringMap implements Map<String, String> {

    private final JedisPoolConfig poolConfig = new JedisPoolConfig();
    private final JedisPool pool;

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

    /**
     * Возвращает количество пар ключ-значение в этой карте, что эквивалентно
     * общему количеству ключей в текущей базе данных Redis.
     * <p><b>ПРЕДУПРЕЖДЕНИЕ:</b> Использует команду {@code KEYS *}, которая может
     * серьезно повлиять на производительность Redis на больших базах данных.</p>
     *
     * @return количество ключей в текущей базе данных Redis.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public int size() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*").size();
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error getting size from Redis for map", e);
        }
    }

    /**
     * Возвращает количество пар ключ-значение в этой карте, что эквивалентно
     * общему количеству ключей в текущей базе данных Redis.
     *
     * @param key ключ, наличие которого в этой карте необходимо проверить.
     * @return количество ключей в текущей базе данных Redis.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    public int size(String key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys(key).size();
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error getting size from Redis for map", e);
        }
    }

    /**
     * Возвращает {@code true}, если эта карта не содержит пар ключ-значение,
     * что эквивалентно проверке, пуста ли текущая база данных Redis.
     * <p><b>ПРЕДУПРЕЖДЕНИЕ:</b> Использует команду {@code KEYS *}, которая может
     * серьезно повлиять на производительность Redis на больших базах данных.</p>
     *
     * @return {@code true} если в текущей базе данных Redis нет ключей.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public boolean isEmpty() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*").isEmpty();
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error checking size of map", e);
        }
    }

    /**
     * Возвращает {@code true}, если эта карта содержит сопоставление для указанного ключа.
     * Это эквивалентно проверке существования ключа верхнего уровня в Redis.
     *
     * @param key ключ, наличие которого в этой карте необходимо проверить.
     * @return {@code true}, если ключ существует в Redis.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public boolean containsKey(Object key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.exists(key.toString());
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error checking contain key: " + key, e);
        }
    }

    /**
     * Возвращает {@code true}, если эта карта сопоставляет один или несколько ключей с указанным значением.
     * <p><b>ПРЕДУПРЕЖДЕНИЕ:</b> Текущая реализация некорректно проверяет, является ли
     * искомое значение {@code value} одним из <strong>имен ключей</strong> в Redis,
     * а не одним из <strong>значений, хранящихся под ключами</strong>.
     * Кроме того, использует команду {@code KEYS *}, что неэффективно.</p>
     * <p>Для корректной проверки потребовалось бы итерировать по всем значениям, что очень затратно.</p>
     *
     * @param value значение, наличие которого в этой карте необходимо проверить.
     * @return {@code true}, если {@code value.toString()} является одним из имен ключей в Redis.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public boolean containsValue(Object value) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys(".*").stream()
                    .map(jedis::get)
                    .anyMatch(redisValue -> redisValue.equals(value.toString()));
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error checking contain value: " + value, e);
        }
    }

    /**
     * Возвращает значение, которому сопоставлен указанный ключ, или {@code null}, если эта карта
     * не содержит сопоставления для ключа. Предполагается, что значение является строкой.
     *
     * @param key ключ, сопоставленное значение которого должно быть возвращено.
     * @return строковое значение, сопоставленное с {@code key}, или {@code null}.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis или ключ хранит не строку.
     */
    @Override
    public String get(Object key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.get(key.toString());
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error getting value by key: " + key.toString(), e);
        }
    }

    /**
     * Связывает указанное значение с указанным ключом в этой карте (операция Redis SET).
     *
     * @param key   ключ, с которым должно быть связано указанное значение.
     * @param value значение, которое должно быть связано с указанным ключом.
     * @return строковый ответ от команды Redis SET (например, "OK").
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public String put(String key, String value) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.set(key, value).equals("OK") ? value : null;
        } catch (JedisException e) {
            throw new IllegalArgumentException(String.format("Error add with key:value -> %s:%s", key, value), e);
        }
    }

    /**
     * Удаляет сопоставление для ключа из этой карты, если оно присутствует (операция Redis GETDEL).
     * Возвращает предыдущее значение, связанное с ключом, или {@code null}, если сопоставления не было.
     * Предполагается, что значение является строкой.
     *
     * @param key ключ, сопоставление для которого должно быть удалено из карты.
     * @return предыдущее строковое значение, связанное с {@code key}, или {@code null}.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis или ключ хранит не строку.
     */
    @Override
    public String remove(Object key) {
        try (Jedis jedis = pool.getResource()) {
            return jedis.getDel(key.toString());
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error remove by key " + key, e);
        }
    }

    /**
     * Копирует все сопоставления из указанной карты в эту карту (используя множественные Redis SET).
     * Эти сопоставления заменят любые сопоставления, которые эта карта имела для
     * любого из ключей, присутствующих в данный момент в указанной карте.
     *
     * @param map сопоставления, которые должны быть сохранены в этой карте.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public void putAll(Map<? extends String, ? extends String> map) {
        try (Jedis jedis = pool.getResource()) {
            map.forEach(jedis::set);
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error adding from another map", e);
        }
    }

    /**
     * Удаляет все сопоставления из этой карты. Карта будет пуста после возврата этого вызова.
     *
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public void clear() {
        try (Jedis jedis = pool.getResource()) {
            jedis.flushDB();
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error clear all data", e);
        }
    }

    /**
     * Возвращает {@link Set} представление ключей, содержащихся в этой карте.
     * Это эквивалентно получению всех ключей из текущей базы данных Redis.
     *
     * @return сет представления ключей, содержащихся в текущей базе Redis.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public Set<String> keySet() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.keys("*");
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error for getting keys", e);
        }
    }

    /**
     * Возвращает {@link Collection} представление значений, содержащихся в этой карте.
     * Это эквивалентно получению значений для всех ключей из текущей базы данных Redis.
     *
     * @return коллекция строковых значений, содержащихся в текущей базе Redis.
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis или какое-либо значение не является строкой.
     */
    @Override
    public Collection<String> values() {
        try (Jedis jedis = pool.getResource()) {
            return new ArrayList<>(jedis.keys("*").stream()
                    .map(jedis::get)
                    .toList());
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error for getting keys", e);
        }
    }

    /**
     * Возвращает {@link Set} представление сопоставлений (пар ключ-значение), содержащихся в этой карте.
     *
     * @return сет представления сопоставлений (вероятно, пустой или некорректный).
     * @throws IllegalArgumentException если происходит ошибка при взаимодействии с Redis.
     */
    @Override
    public Set<Entry<String, String>> entrySet() {
        try (Jedis jedis = pool.getResource()) {
            return jedis.hgetAll("*").entrySet();
        } catch (JedisException e) {
            throw new IllegalArgumentException("Error for getting keys", e);
        }
    }
}
