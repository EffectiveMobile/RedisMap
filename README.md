## Prerequisites
- JDK 17+
- Apache Maven 3.9+
- Docker

## Getting started
```bash
git clone https://github.com/swankygawk/RedisMap.git
cd RedisMap
```

## Launching demo
```bash
docker-compose up -d
mvn compile exec:java -Dexec.mainClass="org.redis.Application"
```

## Launching tests
```bash
mvn test
```
Tests use testcontainers, so make sure to have a running Docker environment
