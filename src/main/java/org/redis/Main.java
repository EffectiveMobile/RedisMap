package org.redis;

import org.redis.service.RedisMap;
import org.redis.service.RedisService;
import redis.clients.jedis.Jedis;

public class Main {
    public static void main(String[] args) {
        RedisService service = new RedisService(new Jedis("http://localhost:6379"));
        RedisMap map = new RedisMap(service, "user:settings:123");

        map.put("theme", "dark");
        map.put("notifications", "enabled");

        System.out.println(map.get("theme"));
        System.out.println(map.get("notifications"));
        System.out.println(map.size());

        map.remove("notifications");
        System.out.println(map.containsKey("notifications"));
        service.closeConnections();
    }
}