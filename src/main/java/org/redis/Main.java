package org.redis;

public class Main {
    public static void main(String[] args) {
        RedisMap redisMap = new RedisMap("key");

        redisMap.put("product", "watch");
        redisMap.put("food", "sandwich");
        redisMap.put("auto", "Toyota");

        System.out.println(redisMap.get("product"));
        System.out.println(redisMap.get("food"));
        System.out.println(redisMap.get("auto"));

        redisMap.remove("product");
        redisMap.remove("food");
        redisMap.remove("auto");

        System.out.println(redisMap.get("product"));
        System.out.println(redisMap.get("food"));
        System.out.println(redisMap.get("auto"));
    }
}