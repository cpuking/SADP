# Assignment 6: Microservices - Set C

> First read `setup.md` (ports, how to run several services) and `ass5/setup.md` (Spring Boot basics).
> Complete ready-to-open Maven projects are in `projects/`.

---

## Q1. API Gateway with Spring Cloud Gateway

**Problem:** Create a Spring Boot application to set up an API gateway in front of the Student Management microservices project using the Spring Cloud Gateway library.

**Idea:** Clients talk only to the gateway on port **8080**. The gateway forwards `/students/**` to student-service (8081) (and `/employees/**` to employee-service (8082)). Routes are defined in Java (`RouteLocator`), which keeps working even when Spring Cloud renames the YAML properties between versions. A filter adds a response header `X-Gateway` so you can **see** that the request went through the gateway.

```text
client -> api-gateway :8080 --/students/**--> student-service :8081
                          \--/employees/**--> employee-service :8082
```

**Spring Initializr:** Maven, Java 17, Artifact `api-gateway`, Package `com.example.gateway`, Spring Boot 3.5.x, Dependencies: **Gateway** (in Initializr it appears as *Reactive Gateway*; artifact `spring-cloud-starter-gateway-server-webflux`). **Do NOT add Spring Web** - the gateway is reactive (WebFlux/Netty) and the two conflict.

**Project structure:**

```text
api-gateway/
├── src/main/
│   ├── java/com/example/gateway/
│   │   ├── GatewayApplication.java
│   │   └── GatewayConfig.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a6c1-api-gateway/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.cloud</groupId>
      <artifactId>spring-cloud-starter-gateway-server-webflux</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-test</artifactId>
      <scope>test</scope>
    </dependency>
  </dependencies>
```

**Code:**

#### `src/main/resources/application.properties`

```properties
spring.application.name=api-gateway
server.port=8080
```

#### `src/main/java/com/example/gateway/GatewayApplication.java`

```java
package com.example.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }
}
```

#### `src/main/java/com/example/gateway/GatewayConfig.java`

```java
package com.example.gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
            // http://localhost:8080/students/**  ->  http://localhost:8081/students/**
            .route("student-service", r -> r.path("/students/**")
                    .filters(f -> f.addResponseHeader("X-Gateway", "SADP-Gateway"))
                    .uri("http://localhost:8081"))
            // optional second service: employees
            .route("employee-service", r -> r.path("/employees/**")
                    .uri("http://localhost:8082"))
            .build();
    }
}
```

**Run:**

```bash
cd api-gateway
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started GatewayApplication in ... seconds` when it is ready.

> **Spring Cloud version:** the pom imports the Spring Cloud BOM `2025.0.2`, which is the release train for Spring Boot **3.5.x**. Boot 4.x needs Spring Cloud `2025.1.x` instead - always match them (the BOM line is the only thing to change).

**Same routes in `application.yml`** (alternative to `GatewayConfig`; note the property prefix: `spring.cloud.gateway.server.webflux.routes` on 2025.0+, older versions used `spring.cloud.gateway.routes`):

```yaml
spring:
  cloud:
    gateway:
      server:
        webflux:
          routes:
            - id: student-service
              uri: http://localhost:8081
              predicates:
                - Path=/students/**
```

**Test:** start student-service (8081), then the gateway (8080):

```bash
curl -s -i -X POST localhost:8080/students -H "Content-Type: application/json" \
  -d '{"name":"Rohan Joshi","course":"MSc CS","email":"rohan@mail.com"}'
curl -s -i localhost:8080/students        # look for the header  X-Gateway: SADP-Gateway
curl -s localhost:8081/students           # same data directly from the service (bypassing gateway)
```

Stop student-service and call `localhost:8080/students` again -> the gateway answers with an error status (`503`/`500`), the client never needs to know the service address.

**Viva:**
- What is an API Gateway and why use one? (single entry point, routing, security, rate limiting, logging)
- What are *route*, *predicate* and *filter* in Spring Cloud Gateway? (where to go / when it matches / what to change on the way)
- Why does the gateway not use Spring Web (servlet)? (it runs on WebFlux/Netty - non-blocking)
- How would the gateway find services by name instead of `localhost:8081`? (Eureka + `lb://student-service`)

---
