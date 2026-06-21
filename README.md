# Space Travel JDBC Console

Консольное Java-приложение для PostgreSQL `postgres`, схемы `space`.

## Возможности

- просмотр клиентов, рейсов и билетов;
- CRUD клиентов через `PreparedStatement`;
- транзакционная покупка билета;
- блокировка капсулы через `SELECT ... FOR UPDATE`;
- семь бизнес-запросов;
- пул соединений HikariCP;
- автоматическая демонстрация без изменения исходных данных.

## Запуск

```bash
docker start lab-psql
mvn clean test
mvn exec:java
```

Автоматическая демонстрация:

```bash
mvn exec:java -Dexec.args="--demo"
```
