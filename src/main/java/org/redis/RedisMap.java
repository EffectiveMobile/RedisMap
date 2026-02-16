package org.redis;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.params.ScanParams;
import redis.clients.jedis.resps.ScanResult;

import java.util.*;

public class RedisMap implements Map<String, String> {

    private final Jedis jedis;

    public RedisMap(Jedis jedis) {
        this.jedis = jedis;
    }

    @Override
    public int size() {
        return Math.toIntExact(jedis.dbSize());
    }

    @Override
    public boolean isEmpty() {
        return jedis.dbSize() == 0;
    }

    @Override
    public boolean containsKey(Object key) {
        if (key instanceof String keyStr) {
            String value = jedis.get(keyStr);
            return value != null;
        } else {
            throw new ClassCastException();
        }
    }

    @Override
    public boolean containsValue(Object value) {
        if (value instanceof String valueStr) {
            Collection<String> values = this.values();
            for (String str : values) {
                if (valueStr.equals(str)) return true;
            }
            return false;
        }else {
            throw new ClassCastException();
        }
    }

    @Override
    public String get(Object key) {
        if (key instanceof String keyStr){
            return jedis.get(keyStr);
        } else {
            throw new ClassCastException();
        }
    }

    @Override
    public String put(String key, String value) {
        String previousValue = jedis.get(key);
        jedis.set(key, value);
        return previousValue;
    }

    @Override
    public String remove(Object key) {
        if (key instanceof String keyStr){
            String previousValue = jedis.get(keyStr);
            jedis.del(keyStr);
            return previousValue;
        } else {
            throw new ClassCastException();
        }
    }

    @Override
    public void putAll(Map<? extends String, ? extends String> m) {
        if (m.isEmpty()) return;
        String[] keysAndValues = new String[m.size() * 2];
        int i = 0;
        for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
            keysAndValues[i++] = entry.getKey();
            keysAndValues[i++] = entry.getValue();
        }
        jedis.mset(keysAndValues);
    }

    @Override
    public void clear() {
        jedis.flushDB();
    }

    @Override
    public Set<String> keySet() {
        return this.getKeySet();
    }

    @Override
    public Collection<String> values() {
        return jedis.mget(this.getKeySet().toArray(new String[0]));
    }

    @Override
    public Set<Entry<String, String>> entrySet() {
        Set<String> keySet = this.getKeySet();
        String[] keysArray = keySet.toArray(new String[0]);
        List<String> values = jedis.mget(keysArray);

        Set<Entry<String, String>> entrySet = new HashSet<>(keySet.size());
        for (int i = 0; i < keysArray.length; i++) {
            entrySet.add(new AbstractMap.SimpleEntry<>(keysArray[i], values.get(i)));
        }
        return entrySet;
    }

    private Set<String> getKeySet() {
        Set<String> keySet = new HashSet<>();
        ScanParams scanParams = new ScanParams().count(500);
        String cursor = ScanParams.SCAN_POINTER_START;
        do {
            ScanResult<String> scanResult = jedis.scan(cursor, scanParams);
            keySet.addAll(scanResult.getResult());
            cursor = scanResult.getCursor();
        } while (!cursor.equals(ScanParams.SCAN_POINTER_START));
        return keySet;
    }
}
