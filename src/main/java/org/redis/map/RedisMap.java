package org.redis.map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.resps.ScanResult;

import java.util.*;

public class RedisMap implements Map<String, String> {

    private static final Logger log = LoggerFactory.getLogger(RedisMap.class);
    private final Jedis jedis;

    public RedisMap(Jedis jedis) {
        this.jedis = jedis;
    }

    @Override
    public int size() {
        return (int) jedis.dbSize();
    }

    @Override
    public boolean isEmpty() {
        return jedis.dbSize() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        return jedis.exists(key.toString());
    }

    @Override
    public boolean containsValue(Object value) {

        String cursor = "0";

        do {
            ScanResult<String> scanResult = jedis.scan(cursor);
            for (String key : scanResult.getResult()) {
                String foundValue = jedis.get(key);
                if (Objects.equals(foundValue, value)) {
                    log.info("Нашёл ключ: {}", key);
                    return true;
                }
            }
            cursor = scanResult.getCursor();
        } while (!"0".equals(cursor));

        return false;
    }

    @Override
    public String get(Object key) {
        return jedis.get(key.toString());
    }

    @Override
    public String put(String key, String value) {

        String oldValue = jedis.get(key);
        jedis.set(key, value);
        return oldValue;

    }

    @Override
    public String remove(Object key) {

        String value = jedis.get(key.toString());
        jedis.del(key.toString());
        return value;

    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        m.forEach(jedis::set);
    }

    @Override
    public void clear() {
        jedis.flushDB();
    }

    @Override
    public Set<String> keySet() {
        return jedis.keys("*");
    }

    @Override
    public Collection<String> values() {

        String cursor = "0";
        List<String> values = new ArrayList<>();

        do {
            ScanResult<String> scanResult = jedis.scan(cursor);
            List<String> keys = scanResult.getResult();

            for (String key : keys) {
                String value = jedis.get(key);
                values.add(value);
            }

            cursor = scanResult.getCursor();
        } while (!"0".equals(cursor));

        return values;
    }

    @Override
    public Set<Entry<String, String>> entrySet() {

        String cursor = "0";
        Set<Entry<String, String>> values = new HashSet<>();

        do {
            ScanResult<String> scanResult = jedis.scan(cursor);
            List<String> keys = scanResult.getResult();

            for (String key : keys) {
                String value = jedis.get(key);
                values.add(Map.entry(key, value));
            }

            cursor = scanResult.getCursor();
        } while (!"0".equals(cursor));

        return values;
    }


}
