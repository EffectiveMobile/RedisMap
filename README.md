# RedisMap

Простая реализация интерфейса `Map<String, String>` с использованием Redis через Jedis клиент.

##  Цель проекта

Показать, как можно создать прослойку между Redis и стандартным Java интерфейсом Map.

##  Быстрый старт

### Предварительные требования
- Java 17 или выше
- Maven 3.6+
- Docker Desktop

### 1. Запуск Redis
```bash
# Запуск Redis в Docker
docker-compose up -d

# Проверка статуса
docker ps

# Остановка Redis
docker-compose down
```

### 2. Сборка проекта
```bash
# Очистка и компиляция
mvn clean compile

# Сборка JAR файла
mvn clean package
```

### 3. Запуск примера
```bash
# через JAR файл
java -cp target/classes org.redis.Main
```

### 4. Запуск тестов
```bash
# Все тесты
mvn test
```

##  Что делает проект

`RedisMap` - это класс, который реализует интерфейс `Map<String, String>` и использует Redis для хранения данных.

### Основные возможности:
-  **Полная совместимость** с `Map<String, String>`
-  **Namespace изоляция** - разные экземпляры не пересекаются
-  **Простота использования** - работает как обычная Map
-  **Автоматическое управление ресурсами** - try-with-resources

### Архитектура:
- **RedisMap**: Реализует Map<String, String>
- **Jedis**: Java клиент для Redis
- **Redis Hash**: Структура данных для хранения key-value пар
- **Namespace**: Префикс для изоляции данных

##  Тестирование

Проект включает простые тесты, которые проверяют:
- **Базовые операции Map** (put, get, remove, clear)
- **Методы коллекций** (keySet, values, entrySet)
- **Обработку edge cases** (null ключи, неверные типы)
- **Изоляцию namespace** между разными экземплярами
- **Метод putAll** для массового добавления


### Описание файлов:
- **`RedisMap.java`**: Реализация интерфейса Map<String, String>
- **`Main.java`**: Демонстрация возможностей RedisMap
- **`RedisMapTest.java`**: JUnit тесты для проверки функциональности
- **`pom.xml`**: Зависимости (Jedis, JUnit) и плагины Maven
- **`docker-compose.yaml`**: Конфигурация Redis контейнера
