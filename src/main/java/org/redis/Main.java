package org.redis;

import redis.clients.jedis.Jedis;
import java.util.Map;

/**
 * Простой пример с демонстрацией основных возможностей использования RedisMap.
 */
public class Main {
    public static void main(String[] args) {

        try (Jedis jedis = new Jedis("localhost", 6379)) {
            System.out.println(" Redis connection: " + jedis.ping());

            RedisMap redisMap = new RedisMap(jedis, "example:map");

            System.out.println("Empty map size: " + redisMap.size());
            System.out.println("Map is empty: " + redisMap.isEmpty());

            System.out.println("\nAdding elements...");
            redisMap.put("name", "John");
            redisMap.put("age", "25");
            redisMap.put("city", "Moscow");

            System.out.println("Size after adding: " + redisMap.size());

            System.out.println("\nGetting elements:");
            System.out.println("name: " + redisMap.get("name"));
            System.out.println("age: " + redisMap.get("age"));
            System.out.println("city: " + redisMap.get("city"));

            System.out.println("\nChecking existence:");
            System.out.println("Contains key 'name': " + redisMap.containsKey("name"));
            System.out.println("Contains key 'email': " + redisMap.containsKey("email"));

            System.out.println("\nUpdating element:");
            String oldAge = redisMap.put("age", "26");
            System.out.println("Old age: " + oldAge);
            System.out.println("New age: " + redisMap.get("age"));

            System.out.println("\nAll keys: " + redisMap.keySet());
            System.out.println("All values: " + redisMap.values());

            System.out.println("\nRemoving element:");
            String removedCity = redisMap.remove("city");
            System.out.println("Removed city: " + removedCity);
            System.out.println("Size after removal: " + redisMap.size());

            System.out.println("\nUsing putAll:");
            Map<String, String> additionalData = Map.of(
                    "profession", "Programmer",
                    "experience", "3 years"
            );
            redisMap.putAll(additionalData);
            System.out.println("Size after putAll: " + redisMap.size());

            System.out.println("\nAll entries:");
            for (Map.Entry<String, String> entry : redisMap.entrySet()) {
                System.out.println("  " + entry.getKey() + " = " + entry.getValue());
            }

            System.out.println("\nClearing map:");
            redisMap.clear();
            System.out.println("Size after clearing: " + redisMap.size());
            System.out.println("Map is empty: " + redisMap.isEmpty());

            System.out.println("\n Demonstration completed successfully!");

        } catch (Exception e) {
            System.err.println(" Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}