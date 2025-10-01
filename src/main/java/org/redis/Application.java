package org.redis;

import redis.clients.jedis.Jedis;

import java.util.Map;

@SuppressWarnings({"CallToPrintStackTrace", "ConstantValue"})
public final class Application {
    public static void main(String[] args) {
        try (Jedis jedis = new Jedis("localhost", 6379)) {
            Map<String, String> userCache = new RedisMap(jedis, "users-cache");
            userCache.clear();

            System.out.println("\n--- Демонстрация RedisMap ---");
            System.out.println("\nНачальное состояние: isEmpty: " + userCache.isEmpty() + ", Размер: " + userCache.size());

            // --------------------------------------------------------------------------

            System.out.println("\n1. Добавление пользователей");

            userCache.put("user:1", "Alice");
            userCache.put("user:2", "Bob");
            String previousValue = userCache.put("user:3", "Charlie");

            System.out.println("put(\"user:3\", \"Charlie\") вернул: " + previousValue);
            System.out.println("Текущий размер: " + userCache.size());

            // --------------------------------------------------------------------------

            System.out.println("\n2. Получение данных");

            String user1 = userCache.get("user:1");

            System.out.println("Значение для \"user:1\": " + user1);
            System.out.println("Есть ли ключ \"user:2\"? " + userCache.containsKey("user:2"));
            System.out.println("Есть ли значение \"Diana\"? " + userCache.containsValue("Diana"));

            // --------------------------------------------------------------------------

            System.out.println("\n3. Обновление пользователя \"user:3\"");

            previousValue = userCache.put("user:3", "Charles");

            System.out.println("put(\"user:3\", \"Charles\") вернул старое значение: " + previousValue);
            System.out.println("Новое значение для \"user:3\": " + userCache.get("user:3"));

            // --------------------------------------------------------------------------

            System.out.println("\n4. Все пользователи:");

            for (Map.Entry<String, String> entry : userCache.entrySet()) {
                System.out.printf("  - Ключ: %s, Значение: %s%n", entry.getKey(), entry.getValue());
            }

            // --------------------------------------------------------------------------

            System.out.println("\n5. Удаление пользователя \"user:2\"");

            String removedUser = userCache.remove("user:2");

            System.out.println("Удаленное значение: " + removedUser);
            System.out.println("Размер после удаления: " + userCache.size());

            // --------------------------------------------------------------------------

            System.out.println("\n6. Очистка");

            userCache.clear();

            System.out.println("Финальное состояние: isEmpty: " + userCache.isEmpty() + ", Размер: " + userCache.size());

            // --------------------------------------------------------------------------

            System.out.println("\n--- Окончание демонстрации ---");
        } catch (Exception e) {
            System.err.println("Ошибка при работе с Redis: " + e.getMessage());
            e.printStackTrace();
        }
    }
}