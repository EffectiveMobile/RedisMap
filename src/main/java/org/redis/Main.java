package org.redis;

import java.util.HashMap;
import java.util.Map;

public class Main {
    public static void main(String[] args) {

        Map<String, String> redisMap = new RedisMap();

        System.out.println("=== clear() ===");
        redisMap.clear();

        System.out.println("isEmpty: " + redisMap.isEmpty());
        System.out.println("size: " + redisMap.size());

        System.out.println("\n=== put() ===");
        redisMap.put("name", "Alex");
        redisMap.put("city", "Chisinau");
        redisMap.put("job", "Java Developer");

        System.out.println("size: " + redisMap.size());
        System.out.println("isEmpty: " + redisMap.isEmpty());

        System.out.println("\n=== get() ===");
        System.out.println("name: " + redisMap.get("name"));
        System.out.println("city: " + redisMap.get("city"));

        System.out.println("\n=== containsKey() ===");
        System.out.println("contains 'name': " + redisMap.containsKey("name"));
        System.out.println("contains 'age': " + redisMap.containsKey("age"));

        System.out.println("\n=== containsValue() ===");
        System.out.println("contains 'Alex': " + redisMap.containsValue("Alex"));
        System.out.println("contains 'Berlin': " + redisMap.containsValue("Berlin"));

        System.out.println("\n=== keySet() ===");
        System.out.println(redisMap.keySet());

        System.out.println("\n=== values() ===");
        System.out.println(redisMap.values());


        System.out.println("\n=== entrySet() ===");
        for (var entry : redisMap.entrySet()) {
            System.out.println(entry.getKey() + " = " + entry.getValue());
        }

        System.out.println("\n=== remove() ===");
        System.out.println(redisMap.remove("city"));
        System.out.println("contains 'city': " + redisMap.containsKey("city"));
        System.out.println("size: " + redisMap.size());

        System.out.println("\n=== putAll() ===");
        Map<String, String> newData = new HashMap<>();
        newData.put("language", "Java");
        newData.put("level", "Middle");

        redisMap.putAll(newData);

        System.out.println("entrySet after putAll:");
        redisMap.entrySet().forEach(System.out::println);

        System.out.println("\n=== final clear() ===");
        redisMap.clear();

        System.out.println("isEmpty: " +redisMap.isEmpty());
        System.out.println("size: " + redisMap.size());

    }
}