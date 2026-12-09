# Assignment 6: Microservices - common setup (read once)

> **Status note:** like Assignment 5, these projects were syntax-checked but not built or run where they were written. Run each once at home. The Spring/Maven basics (JDK 17, creating a project, troubleshooting) are in `ass5/setup.md`.

## 1. Idea
A **monolith** is one big application. **Microservices** split it into small independent services, each with its own process, port and (often) database, talking over lightweight HTTP/REST.

Ports used in this assignment:

| Service | Port | Project |
|---|---|---|
| api-gateway | 8080 | `a6c1-api-gateway` |
| student-service | 8081 | `a6a1-student-service` |
| employee-service | 8082 | from Assignment 5 Set B Q2 (`a5b2-employee-service`) |
| hr-service | 8083 | `a6b1-hr-service` |
| message-service | 8084 | `a6b1-message-service` |

Every service needs a **different** `server.port` or they cannot run together.

## 2. Running several services
Each service = its own project = its own terminal (or Eclipse *Run As -> Spring Boot App*, each starts in its own console tab):

```bash
cd student-service && mvn spring-boot:run      # terminal 1
cd api-gateway     && mvn spring-boot:run      # terminal 2
```
Start the services first, the gateway last.

## 3. Concepts from the lab book (viva)
- **Service discovery (Eureka):** services register themselves with a registry and find each other by name instead of hard-coded `localhost:port`. Spring Cloud Netflix Eureka (`@EnableEurekaServer` / `@EnableDiscoveryClient`).
- **Centralised configuration (Spring Cloud Config):** one config server serves the `application.properties` of all services (usually from a Git repo).
- **Circuit breaker (Resilience4j; Hystrix is the old one):** if a service keeps failing, calls to it are cut off quickly and a fallback is returned, so one failure does not take down every caller. `HrController` in `a6b1` shows the simplest form of this idea: it catches the failure and returns `503`.
- **API Gateway (Spring Cloud Gateway):** the single entry point for all clients. It *routes* requests (`/students/**` -> student-service) and can add filters (auth, logging, rate limiting, headers).
- **Service-to-service call:** `RestTemplate` (used here), `RestClient`/`WebClient`, or OpenFeign.
