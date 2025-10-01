package org.redis;

import com.google.common.annotations.VisibleForTesting;
import lombok.NonNull;
import redis.clients.jedis.Jedis;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static com.google.common.base.Preconditions.checkNotNull;
import static com.google.common.base.Preconditions.checkState;

/**
 * Реализация интерфейса {@link Map} для строк, использующая Redis в качестве хранилища
 * <br><br>
 * Все пары ключ-значение хранятся в одной структуре данных Redis Hash,
 * имя которой задаётся через конструктор
 * <br><br>
 * Особенности реализации:
 * <ul>
 *     <li><strong>Не поддерживает</strong> {@code null} в качестве ключей и значений.
 *     При попытке использовать {@code null} будет выброшено исключение {@code NullPointerException}</li>
 *     <li>Методы, возвращающие коллекции ({@link #keySet()}, {@link #values()}, {@link #entrySet()}),
 *     возвращают <strong>копию</strong> данных на момент вызова, а не "живое" представление</li>
 *     <li>Потокобезопасность этого класса зависит от потокобезопасности переданного клиента {@link Jedis}.
 *     Стандартные экземпляры {@code Jedis} не являются потокобезопасными</li>
 * </ul>
 */
@SuppressWarnings("ClassCanBeRecord")
public class RedisMap implements Map<String, String> {
    private final Jedis jedis;
    private final String mapKey;

    /**
     * Создаёт новый экземпляр {@code RedisMap}, связанный с определённым ключом в Redis
     *
     * @param jedis клиент Jedis для взаимодействия с Redis
     * @param mapKey ключ, под которым в Redis будет храниться хэш
     *
     * @throws NullPointerException если {@code jedis} или {@code mapKey} являются {@code null}
     */
    public RedisMap(Jedis jedis, String mapKey) {
        this.jedis = checkNotNull(jedis, "jedis client cannot be null");
        this.mapKey = checkNotNull(mapKey, "mapKey cannot be null");
    }

    /**
     * Возвращает количество пар ключ-значение в этом {@code RedisMap}
     *
     * @return количество пар ключ-значение
     *
     * @throws IllegalStateException если количество элементов в Redis превышает {@link Integer#MAX_VALUE}
     */
    @Override
    public int size() {
        long realSize = jedis.hlen(mapKey);
        checkState(
                realSize <= Integer.MAX_VALUE,
                "RedisMap size exceeds Integer.MAX_VALUE: " + realSize
        );

        return (int) realSize;
    }

    /**
     * Проверяет, содержит ли этот {@code RedisMap} пары ключ-значение
     *
     * @return {@code true} если RedisMap пуст
     */
    @Override
    public boolean isEmpty() {
        return jedis.hlen(mapKey) == 0L;
    }

    /**
     * Проверяет, содержит ли этот {@code RedisMap} сопоставление для указанного ключа
     *
     * @param key ключ, наличие которого необходимо проверить
     *
     * @return • {@code true} если сопоставление существует
     * <br>
     * • {@code false} если сопоставления не существует или если {@code key} не является {@code String}
     */
    @Override
    public boolean containsKey(Object key) {
        if (!(key instanceof String)) {
            return false; // работает и с key == null
        }

        return jedis.hexists(mapKey, (String) key);
    }

    /**
     * Проверяет, сопоставляет ли этот {@code RedisMap} один или несколько ключей с указанным значением
     *
     * @param value значение, наличие которого необходимо проверить
     *
     * @return • {@code true} если сопоставление существует
     * <br>
     * • {@code false} если сопоставления не существует или если {@code value} не является {@code String}
     */
    @Override
    public boolean containsValue(Object value) {
        if (!(value instanceof String)) {
            return false; // работает и с value == null
        }

        // может быть медленным для больших мап
        // в таком случае можно использовать итеративный HSCAN
        return jedis.hvals(mapKey).contains((String) value);
    }

    /**
     * Получает значение, с которым сопоставлен указанный ключ
     *
     * @param key ключ, сопоставленное значение которого нужно получить
     *
     * @return • полученное значение
     * <br>
     * • {@code null} если сопоставления нет или если {@code key} не является {@code String}
     */
    @Override
    public String get(Object key) {
        if (!(key instanceof String)) {
            return null; // работает и с key == null
        }

        return jedis.hget(mapKey, (String) key);
    }

    /**
     * Связывает указанное значение с указанным ключом в этом {@code RedisMap}
     *
     * @param key ключ, с которым должно быть связано указанное значение
     * @param value значение, которое должно быть связано с указанным ключом
     *
     * @return • предыдущее значение, связанное с {@code key}
     * <br>
     * • {@code null} если его не было
     *
     * @throws NullPointerException если {@code key} или {@code value} являются {@code null}
     */
    @Override
    public String put(String key, String value) {
        checkNotNull(key, "key cannot be null");
        checkNotNull(value, "value cannot be null");

        String oldValue = jedis.hget(mapKey, key);
        jedis.hset(mapKey, key, value);
        return oldValue;
    }

    /**
     * Удаляет сопоставление для ключа из этого {@code RedisMap}, если оно существует
     *
     * @param key ключ, чьё значение должно быть удалено
     *
     * @return • значение, которое было сопоставлено с указанным ключом
     * <br>
     * • {@code null} если сопоставления не было или если {@code key} не является {@code String}
     */
    @Override
    public String remove(Object key) {
        if (!(key instanceof String keyString)) {
            return null; // работает и с key == null
        }

        String oldValue = jedis.hget(mapKey, keyString);
        if (oldValue != null) {
            jedis.hdel(mapKey, keyString);
        }

        return oldValue;
    }

    /**
     * Копирует все сопоставления из указанного {@code Map} в этот {@code RedisMap}.
     * <br>
     * Атомарная операция: либо все элементы добавляются успешно, либо, в случае ошибки,
     * не будет добавлен ни один элемент
     *
     * @param m {@code Map}, элементы которого будут добавлены
     *
     * @throws NullPointerException
     * <br>
     * • если {@code m} является {@code null}
     * <br>
     * • если любой из ключей в {@code m} является {@code null}
     * <br>
     * • если любое из значений в {@code m} является {@code null}
     */
    @Override
    @SuppressWarnings("NullableProblems") // проверяем m на null вручную
    public void putAll(Map<? extends String, ? extends String> m) {
        checkNotNull(m,  "m cannot be null");

        if (m.isEmpty()) {
            return;
        }

        for (Map.Entry<? extends String, ? extends String> entry : m.entrySet()) {
            checkNotNull(entry.getKey(), "key in m cannot be null");
            checkNotNull(entry.getValue(), "value in m cannot be null");
        }

        jedis.hset(mapKey, new HashMap<>(m));
    }

    /**
     * Удаляет все сопоставления из этого {@code RedisMap}
     */
    @Override
    public void clear() {
        jedis.del(mapKey);
    }

    // -------------------------------------------------------------------------------------
    // Следующие методы возвращают снимок данных (копию), а не "живое" представление (view)
    // Изменения в возвращенной коллекции не повлияют на данные в Redis, и наоборот

    /**
     * Возвращает {@link Set} ключей, содержащихся в этом {@code RedisMap}
     * <br><br>
     * Возвращаемый {@code Set} является <strong>копией</strong> данных из Redis на момент вызова.
     * Изменения в этом {@code Set} не отразятся в этом {@code RedisMap}, а изменения в этом {@code RedisMap}
     * не отразятся в ранее полученном {@code Set}
     *
     * @return множество ключей из этого {@code RedisMap}
     */
    @Override
    @NonNull
    public Set<String> keySet() {
        return jedis.hkeys(mapKey);
    }

    /**
     * Возвращает {@link Collection} значений, содержащихся в этом {@code RedisMap}
     * <br><br>
     * Возвращаемый {@code Collection} является <strong>копией</strong> данных из Redis на момент вызова.
     * Изменения в этом {@code Collection} не отразятся в этом {@code RedisMap}, а изменения в этом {@code RedisMap}
     * не отразятся в ранее полученном {@code Collection}
     *
     * @return коллекция значений из этого {@code RedisMap}
     */
    @Override
    @NonNull
    public Collection<String> values() {
        return jedis.hvals(mapKey);
    }

    /**
     * Возвращает {@link Set} сопоставлений ключ-значение, содержащихся в этом {@code RedisMap}
     * <br><br>
     * Возвращаемый {@code Set} является <strong>копией</strong> данных из Redis на момент вызова.
     * Изменения в этом {@code Set} не отразятся в этом {@code RedisMap}, а изменения в этом {@code RedisMap}
     * не отразятся в ранее полученном {@code Set}
     *
     * @return множество сопоставлений ключ-значение из этого {@code RedisMap}
     */
    @Override
    @NonNull
    public Set<Entry<String, String>> entrySet() {
        return jedis.hgetAll(mapKey).entrySet();
    }
    // -------------------------------------------------------------------------------------


    /**
     * Удаляет весь хэш из Redis.
     * <br><br>
     * Предназначен <strong>только для использования в тестах</strong> для очистки состояния
     */
    @VisibleForTesting
    void destroyForTesting() {
        jedis.del(mapKey);
    }
}
