package com.learn.docker;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Docker Compose 全链路验证接口：
 * - GET /hello : 验证 Nginx -> Spring Boot 反向代理与容器主机名
 * - GET /db    : 验证 Spring Boot -> MySQL (mysql:3306) 连通性
 * - GET /redis : 验证 Spring Boot -> Redis (redis:6379) 连通性与自增计数
 */
@RestController
public class DemoController {

    private final JdbcTemplate jdbcTemplate;
    private final StringRedisTemplate redisTemplate;

    public DemoController(JdbcTemplate jdbcTemplate, StringRedisTemplate redisTemplate) {
        this.jdbcTemplate = jdbcTemplate;
        this.redisTemplate = redisTemplate;
    }

    /**
     * 第一步：返回容器主机名与当前时间，确认请求经过 Nginx 到达 Spring Boot 容器。
     */
    @GetMapping("/hello")
    public Map<String, Object> hello() throws UnknownHostException {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("message", "Hello from Spring Boot inside Docker!");
        result.put("hostname", InetAddress.getLocalHost().getHostName());
        result.put("time", LocalDateTime.now().toString());
        return result;
    }

    /**
     * 第二步：执行最小 SQL 查询，确认通过服务名 mysql 访问数据库正常。
     */
    @GetMapping("/db")
    public Map<String, Object> checkDatabase() {
        Map<String, Object> row = jdbcTemplate.queryForMap("SELECT DATABASE() AS db, NOW() AS db_time");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "ok");
        result.put("database", row.get("db"));
        result.put("dbTime", String.valueOf(row.get("db_time")));
        return result;
    }

    /**
     * 第三步：对 Redis 计数器执行自增，每刷新一次数字 +1。
     */
    @GetMapping("/redis")
    public Map<String, Object> checkRedis() {
        Long count = redisTemplate.opsForValue().increment("demo:visit:count");
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("status", "ok");
        result.put("key", "demo:visit:count");
        result.put("visitCount", count);
        return result;
    }
}
