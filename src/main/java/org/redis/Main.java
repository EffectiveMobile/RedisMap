package org.redis;

import java.util.Map;

public class Main {
    public static void main(String[] args) {

        RedisMap map = new RedisMap("myKey");
        System.out.println("Is empty? " + map.isEmpty());

        map.put("name", "Ivan");
        map.put("age", "25");
        map.put("city", "Moscow");

        System.out.println("Is empty? " + map.isEmpty());
        System.out.println("name: " + map.get("name"));
        System.out.println("age: " + map.get("age"));
        System.out.println("city: " + map.get("city"));
        System.out.println("size = " + map.size());
        System.out.println("contains key \"name\"? " + map.containsKey("name"));
        System.out.println("contains value \"Ivan\"? " + map.containsValue("Ivan"));
        map.remove("city");
        System.out.println("city: " + map.get("city"));
        System.out.println("Keys: ");
        System.out.println(map.keySet());
        System.out.println("Values: ");
        System.out.println(map.values());
        System.out.println();
        System.out.println("Добавим еще пары:");
        Map<String, String> map2 = Map.of("weight", "80kg", "height", "180cm", "colorEys", "blue");
        map.putAll(map2);
        System.out.println(map.entrySet());
        System.out.println("clear");
        map.clear();
        System.out.println("size = " + map.size());
    }
}