# Spring Boot Database Example

Requires Java 21+, Maven and Docker.

Start MariaDB:

```bash
docker compose up -d
```

Start the application:

```bash
mvn spring-boot:run
```

Connection details (see `application.properties`):

| Setting  | Value                                   |
|----------|-----------------------------------------|
| JDBC URL | `jdbc:mariadb://localhost:3306/example` |
| User     | `example`                               |
| Password | `example`                               |

Open a SQL shell in the container:

```bash
docker compose exec mariadb mariadb -u example -pexample example
```

Create the table for the JDBC example:

```sql
CREATE TABLE employees (
    id   INT PRIMARY KEY,
    name VARCHAR(255)
);
```

Or as a one-liner without opening the shell:

```bash
docker compose exec mariadb mariadb -u example -pexample example \
  -e "CREATE TABLE employees (id INT PRIMARY KEY, name VARCHAR(255));"
```

Read data with:

```sql
SELECT * FROM employees;
```

Stop and remove the database (`-v` also deletes the data):

```bash
docker compose down -v
```
