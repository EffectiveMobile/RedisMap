package org.redis;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        JedisPoolConfig poolConfig = new JedisPoolConfig();
        try (JedisPool pool = new JedisPool(poolConfig, "localhost", 6379)) {
            RedisMap map = new RedisMap(pool, "demo");

            System.out.println("\n--- put / get / size ---");
            System.out.println("put(a, 1) returned: " + map.put("a", "1"));
            System.out.println("get(a) = " + map.get("a"));
            System.out.println("size = " + map.size());

            System.out.println("\n--- overwrite ---");
            System.out.println("put(a, 100) returned previous: " + map.put("a", "100"));
            System.out.println("get(a) = " + map.get("a"));

            System.out.println("\n--- add more keys ---");
            map.put("b", "2");
            map.put("c", "3");
            System.out.println("size = " + map.size());
            System.out.println("containsKey(\"b\") = " + map.containsKey("b"));
            System.out.println("containsValue(\"2\") = " + map.containsValue("2"));

            System.out.println("\n--- keySet / values / entrySet ---");
            System.out.println("keySet = " + map.keySet());
            System.out.println("values = " + map.values());
            System.out.println("entrySet = " + map.entrySet());

            System.out.println("\n--- putAll ---");
            Map<String, String> toPut = new HashMap<>();
            toPut.put("x", "10");
            toPut.put("y", "20");
            map.putAll(toPut);
            System.out.println("After putAll, size = " + map.size());
            System.out.println("entrySet = " + map.entrySet());

            System.out.println("\n--- remove ---");
            System.out.println("remove(\"b\") returned: " + map.remove("b"));
            System.out.println("containsKey(\"b\") = " + map.containsKey("b"));
            System.out.println("keySet = " + map.keySet());

            System.out.println("\n--- clear ---");
            map.clear();
            System.out.println("After clear, size = " + map.size());
            System.out.println("keySet = " + map.keySet());
        } catch (Exception e) {
            System.err.println("Ошибка в работе RedisMap: " + e.getMessage());
        }
    }
}