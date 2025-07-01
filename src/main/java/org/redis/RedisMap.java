package org.redis;

import redis.clients.jedis.Jedis;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class RedisMap implements Map<String,String> {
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
    return size() == 0;
  }

  @Override
  public boolean containsKey(Object key) {
    return jedis.exists((String) key);
  }

  @Override
  public boolean containsValue(Object value) {
    return jedis.keys("*").stream()
        .anyMatch(key -> value.equals(jedis.get(key)));
  }

  @Override
  public String get(Object key) {
    return jedis.get((String) key);
  }

  @Override
  public String put(String key, String value) {
    return jedis.set(key, value);
  }

  @Override
  public String remove(Object key) {
    String value = get(key);
    jedis.del((String) key);
    return value;
  }

  @Override
  public void putAll(Map<? extends String, ? extends String> m) {
    for (Entry<? extends String, ? extends String> entry : m.entrySet()) {
      put(entry.getKey(), entry.getValue());
    }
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
    List<String> values = new ArrayList<>();
    for (String key : jedis.keys("*")) {
      values.add(jedis.get(key));
    }
    return values;
  }

  @Override
  public Set<Entry<String, String>> entrySet() {
    Set<Entry<String, String>> entrySet = new HashSet<>();
    for (String key : jedis.keys("*")) {
      entrySet.add(new AbstractMap.SimpleEntry<>(key, jedis.get(key)));
    }
    return entrySet;
  }
}
