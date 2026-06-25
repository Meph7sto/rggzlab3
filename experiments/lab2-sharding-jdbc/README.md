# Lab 2.4 Sharding-JDBC

This standalone module validates the Lab 2 data-layer prerequisite used as the base for the Lab 3 quality test.

The selected route is ShardingSphere-JDBC, so Mycat is not required for the final experiment. The demo keeps the main Cloudys microservice build unchanged and provides an isolated sharding proof:

- `db1.users`: non-sharded reference table
- `db2.item` and `db3.item`: logical `item` table horizontally sharded by `id`
- Rule: `db${id % 2 + 2}`

## Start MySQL

From the repository root:

```bash
docker compose -f deploy/lab2/mysql/docker-compose.sharding.yml up -d
```

The init script creates `db1`, `db2`, and `db3`.

## Run Demo

From the repository root:

```bash
mvn -f experiments/lab2-sharding-jdbc/pom.xml exec:java
```

If your MySQL username, password, host, or port differs, edit:

```text
experiments/lab2-sharding-jdbc/src/main/resources/sharding-config.yaml
```

## Verification Points

- `users` inserts and queries through logical `db1.users`
- `item` inserts through the logical table and routes odd IDs to `db3.item`
- `item` inserts through the logical table and routes even IDs to `db2.item`
- ShardingSphere prints actual SQL when `sql-show: true`
