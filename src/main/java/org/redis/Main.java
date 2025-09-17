package org.redis;

public class Main {
    public static void main(String[] args) {
        MapRedisImpl<String, String> mapRedis = new MapRedisImpl<>(String.class, String.class);
        mapRedis.put("Key", "Value");
        System.out.println(mapRedis.containsKey("Key"));
    }
}