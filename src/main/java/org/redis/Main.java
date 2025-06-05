package org.redis;

import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        JedisPoolConfig config = new JedisPoolConfig();

        try (JedisPool jedisPool = new JedisPool(config, "localhost", 6379)) {

            Map<String, String> userCache = new RedisMap(jedisPool, "users:");

            userCache.clear();

            userCache.put("1", "John Doe");
            userCache.put("2", "Jane Smith");
            userCache.put("3", "Bob Johnson");

            System.out.println("Размер коллекции: " + userCache.size());
            System.out.println("Пользователь 1: " + userCache.get("1"));
            System.out.println("Содержит пользователя 2: " + userCache.containsKey("2"));

            Map<String, String> newUsers = new HashMap<>();
            newUsers.put("4", "Alice Brown");
            newUsers.put("5", "Charlie Wilson");
            userCache.putAll(newUsers);

            System.out.println("Все ключи: " + userCache.keySet());
            System.out.println("Все значения: " + userCache.values());


            String oldValue = userCache.put("1", "John Smith");
            System.out.println("Старое значение для пользователя 1: " + oldValue);
            System.out.println("Новое значение для пользователя 1: " + userCache.get("1"));

            String removedUser = userCache.remove("3");
            System.out.println("Удален пользователь: " + removedUser);
            System.out.println("Размер после удаления: " + userCache.size());

            for (Map.Entry<String, String> entry : userCache.entrySet()) {
                System.out.println(entry.getKey() + " " + entry.getValue());
            }
        }
    }
}