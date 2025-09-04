# PostgreSQL Database Setup Script

## 1. Install PostgreSQL
If you haven't installed PostgreSQL yet, download and install it from:
https://www.postgresql.org/download/windows/

## 2. Create Database and User
Open PostgreSQL command line (psql) or pgAdmin and run:

```sql
-- Create database
CREATE DATABASE trainrouting;

-- Create user
CREATE USER trainuser WITH PASSWORD 'trainpass';

-- Grant permissions
GRANT ALL PRIVILEGES ON DATABASE trainrouting TO trainuser;

-- Connect to the database
\c trainrouting

-- Grant schema permissions
GRANT ALL ON SCHEMA public TO trainuser;
```

## 3. Verify Connection
Test the connection with:
```bash
psql -h localhost -U trainuser -d trainrouting
```

## 4. Application Configuration
To use PostgreSQL instead of H2, run the application with the postgres profile:
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

Or set the environment variable:
```bash
export SPRING_PROFILES_ACTIVE=postgres
mvn spring-boot:run
```

## 5. Alternative: Use H2 for Development
By default, the application uses H2 in-memory database which is easier for development.
No setup required - just run:
```bash
mvn spring-boot:run
```

You can access H2 console at: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:trainrouting
- User: sa
- Password: password
