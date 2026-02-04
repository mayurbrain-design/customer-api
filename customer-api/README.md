
# Customer Management API (Logging + Lombok)

A Spring Boot RESTful API to manage customers with dynamic membership tier calculation, now with **Lombok**, **structured logging**, and **OpenAPI (Swagger UI)**.

## Key Enhancements
- Lombok annotations across DTOs and entity (`@Getter/@Setter/@Builder/@NoArgsConstructor/@AllArgsConstructor`).
- `@Slf4j` logging in **controllers, services, and exception handler** (and startup log in the main class).
- Centralized logger configuration via `application.yml` and `logback-spring.xml`.
- OpenAPI bean (`OpenApiConfig`) plus bundled `openapi.yaml`; Swagger UI via springdoc starter.

## Tier Rules
- **Silver**: annualSpend < 1000
- **Gold**: 1000 ≤ annualSpend < 10000 **and** lastPurchaseDate within the last 12 months
- **Platinum**: annualSpend ≥ 10000 **and** lastPurchaseDate within the last 6 months

> Tier is computed on-the-fly and **not stored**.

## Run locally
```bash
mvn spring-boot:run
```

- API: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`
- H2 console: `http://localhost:8080/h2-console` (JDBC: `jdbc:h2:mem:customerdb`, user: `sa`)

## Logs
- App logs: level **DEBUG** for `com.example.customerapi` and **INFO** root.
- Pattern set in `application.yml` and `logback-spring.xml`.

## Tests
```bash
mvn test
```

## Project Layout
```
customer-api-logging/
  ├── pom.xml
  ├── src/main/java/com/example/customerapi
  │   ├── CustomerApiApplication.java
  │   ├── config/OpenApiConfig.java
  │   ├── controller/CustomerController.java
  │   ├── domain/CustomerEntity.java
  │   ├── dto/{CustomerRequest,CustomerResponse,ErrorResponse,Tier}.java
  │   ├── exception/{GlobalExceptionHandler,NotFoundException}.java
  │   ├── repository/CustomerRepository.java
  │   └── service/{CustomerService,TierService}.java
  ├── src/main/resources/{application.yml,openapi.yaml,logback-spring.xml}
  └── src/test/java/com/example/customerapi/{CustomerControllerTest,TierServiceTest}.java
```
