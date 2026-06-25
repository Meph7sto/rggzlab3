# Lab 2.5 Redis + Jedis

This module is a standalone Lab 2 prerequisite demo for the Lab 3 system test. It does not replace the Spring Cloud Gateway or the existing microservices.

## Run Redis

```bash
docker compose -f ../../deploy/lab2/redis/docker-compose.redis.yml up -d
```

Default connection:

- Host: `127.0.0.1`
- Port: `6379`
- Password: `redis123`

## Run The Jedis Demo

```bash
mvn -f pom.xml exec:java
```

Environment overrides:

```bash
REDIS_HOST=192.168.56.101 REDIS_PORT=6379 REDIS_PASSWORD=redis123 mvn -f pom.xml exec:java
```

The program validates five Redis data structures required by the guide:

- String: session status with TTL
- Hash: product metadata
- List: ordered workflow items
- Set: unique architecture tags
- Sorted Set: load-balancing algorithm scores
