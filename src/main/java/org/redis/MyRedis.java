package org.redis;

import redis.clients.jedis.Jedis;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public class MyRedis implements Map<String, String> {

	private final Jedis jedis;

	public MyRedis(String host, int port) {
		try {
			this.jedis = new Jedis(host, port);
			if (!jedis.ping().equals("PONG")) {
				throw new RuntimeException("Redis with credentials host: " + host + " port: " + port + " is not available");
			}
		} catch (Exception e) {
			throw new RuntimeException("Redis with credentials host: " + host + " port: " + port + " is not available");
		}
	}

	@Override
	public int size() {
		return jedis.keys("*").size();
	}

	@Override
	public boolean isEmpty() {
		return size() == 0;
	}

	@Override
	public boolean containsKey(Object key) {
		return jedis.exists(key.toString());
	}

	@Override
	public boolean containsValue(Object value) {
		for (String key : keySet()) {
			if (Objects.equals(get(key), value)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String get(Object key) {
		return jedis.get(key.toString());
	}

	@Override
	public String put(String key, String value) {
		jedis.set(key, value);
		return value;
	}

	@Override
	public String remove(Object key) {
		jedis.del(key.toString());
		return "Операция удаления прошла успешно";
	}

	@Override
	public void putAll(Map<? extends String, ? extends String> m) {
		m.forEach(this::put);
	}

	@Override
	public void clear() {
		for (String key : keySet()) {
			jedis.del(key);
		}
	}

	@Override
	public Set<String> keySet() {
		return new HashSet<>(jedis.keys("*"));
	}

	@Override
	public Collection<String> values() {
		Collection<String> values = new ArrayList<>();
		for (String key : keySet()) {
			values.add(get(key));
		}
		return values;
	}

	@Override
	public Set<Entry<String, String>> entrySet() {
		Set<Map.Entry<String, String>> entries = new HashSet<>();
		for (String key : keySet()) {
			entries.add(new AbstractMap.SimpleEntry<>(key, get(key)));
		}
		return entries;
	}
}