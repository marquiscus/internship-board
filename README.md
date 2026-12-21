# Internship board

Web application where students, companies and an administrator manage internship and job offers.
Coursework for Information Systems (Universidad de Zaragoza).

**Stack:** Java, Servlets and JSP, JDBC (DAO/VO), PostgreSQL with PostGIS, Docker, Tomcat 10.1.

## Run it
1. From `bd/`: `docker compose up -d`
2. Load the database:
   ```
   docker exec -i pr3-postgres psql -U postgres -f /scripts/init.sql
   docker exec -i pr3-postgres psql -U postgres -d sisinf_bolsa -f /scripts/ddl.sql
   docker exec -i pr3-postgres psql -U postgres -d sisinf_bolsa -f /scripts/seed.sql
   ```
3. Import `src/` into a Dynamic Web Project (Tomcat 10.1) and add the PostgreSQL JDBC driver and JSTL to `WEB-INF/lib`.

The passwords in `compose.yaml`, `init.sql` and `bd.properties` are for local development only. All sample data is fictitious (test users' password: `bolsa1234`).
