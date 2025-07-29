package org.redis;

import org.redis.service.RedisMap;


public class Main {
    public static void main(String[] args) {

          RedisMap redisMap = new RedisMap("redisMap");
          redisMap.put("key1", "value1");
          redisMap.put("key2", "value2");
          redisMap.put("key3", "value3");
          redisMap.entrySet().forEach(System.out::println);
          redisMap.keySet().forEach(System.out::println);
          redisMap.values().forEach(System.out::println);

    }

}