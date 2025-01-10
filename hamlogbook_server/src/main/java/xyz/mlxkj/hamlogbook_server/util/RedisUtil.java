package xyz.mlxkj.hamlogbook_server.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

//在这个工具包中，我们将实现Redis的一些基本操作
@Component
public class RedisUtil {

    @Autowired
    StringRedisTemplate redisTemplate;

    // 插入数据，并可选地设置过期时间（单位：秒）
    public void set(String key, String value, long expireSeconds) {
        if (expireSeconds > 0) {
            redisTemplate.opsForValue().set(key, value, expireSeconds, TimeUnit.SECONDS);
        } else {
            redisTemplate.opsForValue().set(key, value);
        }
    }

    public String get(String key) {
        // 首先检查这个键是否存在
        Boolean exists = redisTemplate.hasKey(key);
        if (exists == null || !exists) {
            // 如果键不存在或者查询结果为null，直接返回null
            return null;
        }
        // 获取键的值
        String value = redisTemplate.opsForValue().get(key);
        // 检查键的过期时间，如果是-2，说明键已经过期且被自动删除了
        Long expire = redisTemplate.getExpire(key);
        System.out.println("key"+ " expire: " + expire);
        if (expire != null && expire == -2) {
            return null;
        }
        // 如果键的过期时间是-1，说明键没有设置过期时间，返回获取到的值
        if (expire != null && expire == -1) {
            return value;
        }
        // 返回获取到的值，如果值本身是null或空字符串，根据业务需求决定如何处理
        return value;
    }

    // 设置过期时间（单位：秒）
    public void setExpire(String key, long expireSeconds) {
        redisTemplate.expire(key, expireSeconds, java.util.concurrent.TimeUnit.SECONDS);
    }

    //获取过期时间
    public long getExpire(String key) {
        return redisTemplate.getExpire(key);
    }

    //删除数据
    public void delete(String key) {
        //如果键不存在，直接返回
        if (!redisTemplate.hasKey(key)) {
            return;
        }
        //如果键存在，删除键
        redisTemplate.delete(key);
    }


}
