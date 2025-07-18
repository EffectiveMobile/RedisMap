package org.redis.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.redis.exception.RedisNotFoundKeyException;
import redis.clients.jedis.Jedis;

import java.util.Map;

public class RedisService {

    private static final Logger logger = LogManager.getLogger(RedisService.class);

    private final Jedis jedis;

    public RedisService(Jedis jedis) {
        this.jedis = jedis;
    }

    public void createHash(String key, String field, String value) {
        logger.info("Создание Hash Collection - {} - {} - {}",key,field,value);
        jedis.hset(key, field, value);
    }

    public void deleteHashField(String key, String field) {
        logger.info("Удаление поля хэша по ключу- {} - {}",key,field);
        jedis.hdel(key, field);
    }

    public void deleteKey(String key){
        logger.info("Удаление по ключу - {}",key);
        if(!exists(key)){
            throw new RedisNotFoundKeyException("Такой ключ в redis не найден");
        }
        jedis.del(key);
    }

    public boolean exists(String key) {
        logger.info("Проверка есть ли такой ключ: - {}",key);
        return jedis.exists(key);
    }

    public boolean hashFieldExists(String key, String field) {
        logger.info("Проверка есть ли значения по ключу - {} - {}",key,field);
        return jedis.hexists(key, field);
    }

    public Map<String,String> getHashFindByKey(String key){
        logger.info("Получение Hash Collections по ключу - {}",key);
        return jedis.hgetAll(key);
    }

    public void closeConnections() {
        if (jedis != null) {
            try {
                logger.info("Закрытие jedis соединения");
                jedis.close();
            } catch (Exception e) {
                logger.info("Ошибка закрытие подключение jedis", e);
            }
        }
    }
}
