# Assignment 6: Microservices - Set B

> First read `setup.md` (ports, how to run several services) and `ass5/setup.md` (Spring Boot basics).
> Complete ready-to-open Maven projects are in `projects/`.

---

## Q1. HR Application as Microservices - interview message

**Problem:** Create an HR application as microservices to send the message "You have been selected for an interview" to the candidate.

**Idea:** Two services that talk over HTTP.
- **message-service** (port 8084) - its only job is to build and 'send' (print) a message.
- **hr-service** (port 8083) - HR calls `POST /hr/select/{candidate}`; it then calls message-service with `RestTemplate` and returns the message. If message-service is down, hr-service answers `503` instead of crashing.

```text
client -> hr-service :8083 --RestTemplate--> message-service :8084
```

### Service 1: message-service

**Spring Initializr:** Maven, Java 17, Artifact `message-service`, Package `com.example.message`, Dependencies: **Spring Web**

**Project structure:**

```text
message-service/
├── src/main/
│   ├── java/com/example/message/
│   │   ├── MessageController.java
│   │   └── MessageServiceApplication.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a6b1-message-service/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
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
spring.application.name=message-service
server.port=8084
```

#### `src/main/java/com/example/message/MessageServiceApplication.java`

```java
package com.example.message;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MessageServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(MessageServiceApplication.class, args);
    }
}
```

#### `src/main/java/com/example/message/MessageController.java`

```java
package com.example.message;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/messages")
public class MessageController {

    @PostMapping("/interview")
    public String sendInterviewMessage(@RequestParam String name) {
        String message = "Dear " + name + ", You have been selected for an interview";
        System.out.println("[MESSAGE-SERVICE] Sending -> " + message);   // pretend SMS/e-mail
        return message;
    }
}
```

**Run:**

```bash
cd message-service
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started MessageServiceApplication in ... seconds` when it is ready.

### Service 2: hr-service

**Spring Initializr:** Maven, Java 17, Artifact `hr-service`, Package `com.example.hrservice`, Dependencies: **Spring Web**

**Project structure:**

```text
hr-service/
├── src/main/
│   ├── java/com/example/hrservice/
│   │   ├── HrController.java
│   │   └── HrServiceApplication.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a6b1-hr-service/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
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
spring.application.name=hr-service
server.port=8083
message.service.url=http://localhost:8084

# show the reason text of ResponseStatusException in the JSON error body
server.error.include-message=always
```

#### `src/main/java/com/example/hrservice/HrServiceApplication.java`

```java
package com.example.hrservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class HrServiceApplication {

    @Bean
    public RestTemplate restTemplate() {          // HTTP client used to call other microservices
        return new RestTemplate();
    }

    public static void main(String[] args) {
        SpringApplication.run(HrServiceApplication.class, args);
    }
}
```

#### `src/main/java/com/example/hrservice/HrController.java`

```java
package com.example.hrservice;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/hr")
public class HrController {

    private final RestTemplate restTemplate;
    private final String messageServiceUrl;

    public HrController(RestTemplate restTemplate,
                        @Value("${message.service.url}") String messageServiceUrl) {
        this.restTemplate = restTemplate;
        this.messageServiceUrl = messageServiceUrl;
    }

    // HR selects a candidate -> HR service calls the Message service
    @PostMapping("/select/{candidate}")
    public String selectCandidate(@PathVariable String candidate) {
        try {
            return restTemplate.postForObject(
                    messageServiceUrl + "/messages/interview?name={name}",
                    null, String.class, candidate);
        } catch (ResourceAccessException e) {      // message-service is down
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
                    "Message service is not available, try again later");
        }
    }
}
```

**Run:**

```bash
cd hr-service
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started HrServiceApplication in ... seconds` when it is ready.

**Test (both running):**

```bash
curl -s -X POST localhost:8083/hr/select/Rahul
curl -s -X POST "localhost:8083/hr/select/Priya%20Shah"
```

Expected response: `Dear Rahul, You have been selected for an interview`. The **message-service console** prints `[MESSAGE-SERVICE] Sending -> Dear Rahul, ...`.

**Failure test:** stop message-service (Ctrl+C) and call hr-service again -> `503` with `Message service is not available, try again later`.

**Viva:**
- How does one service call another here? (`RestTemplate.postForObject`)
- Why is the other service's URL in `application.properties`? (change without recompiling; Eureka removes hard-coding)
- What happens when message-service is down? What would a circuit breaker add? (stop calling a failing service, return a fallback)
- What is the difference between synchronous (REST) and asynchronous (message queue) communication?

---
