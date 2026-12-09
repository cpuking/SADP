# Assignment 5: Spring Framework - Set B

> First read `setup.md` (JDK 17, creating the project, running, testing, troubleshooting).
> Read it: `curl -s https://raw.githubusercontent.com/cpuking/SADP/main/ass5/setup.md | less`
> Complete ready-to-open Maven projects are in `projects/`.

---

## Q1. ERP System (inventory, sales, finance)

**Problem:** Create an ERP system that handles inventory, sales and financial data using the Spring Framework.

**Idea:** Three modules in one Boot app. **Inventory** = `Product` (stock). **Sales** = `Sale`; `SaleService.sell()` is `@Transactional` - it reduces stock and records the sale together (rolls back if anything fails; refuses if stock is too low). **Finance** = a summary endpoint: total revenue (sum of sales), number of sales, value of stock in hand.

**Spring Initializr:** Maven, Java 17, Artifact `erp`, Package `com.example.erp`, Dependencies: **Spring Web, Spring Data JPA, H2 Database**

**Project structure:**

```text
erp/
├── src/main/
│   ├── java/com/example/erp/
│   │   ├── ErpApplication.java
│   │   ├── FinanceController.java
│   │   ├── Product.java
│   │   ├── ProductController.java
│   │   ├── ProductRepository.java
│   │   ├── Sale.java
│   │   ├── SaleController.java
│   │   ├── SaleRepository.java
│   │   └── SaleService.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a5b1-erp/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-data-jpa</artifactId>
    </dependency>
    <dependency>
      <groupId>com.h2database</groupId>
      <artifactId>h2</artifactId>
      <scope>runtime</scope>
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
spring.application.name=erp
server.port=8080
spring.datasource.url=jdbc:h2:mem:erpdb
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.h2.console.enabled=true

# show the reason text of ResponseStatusException in the JSON error body
server.error.include-message=always
```

#### `src/main/java/com/example/erp/ErpApplication.java`

```java
package com.example.erp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ErpApplication {
    public static void main(String[] args) {
        SpringApplication.run(ErpApplication.class, args);
    }
}
```

#### `src/main/java/com/example/erp/FinanceController.java`

```java
package com.example.erp;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    public record FinanceSummary(double totalRevenue, int numberOfSales, double inventoryValue) { }

    private final ProductRepository products;
    private final SaleRepository sales;

    public FinanceController(ProductRepository products, SaleRepository sales) {
        this.products = products;
        this.sales = sales;
    }

    @GetMapping("/summary")
    public FinanceSummary summary() {
        double revenue = sales.findAll().stream().mapToDouble(Sale::getTotalAmount).sum();
        int count = (int) sales.count();
        double stockValue = products.findAll().stream()
                .mapToDouble(p -> p.getPrice() * p.getQuantity()).sum();
        return new FinanceSummary(revenue, count, stockValue);
    }
}
```

#### `src/main/java/com/example/erp/Product.java`

```java
package com.example.erp;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Product {                       // INVENTORY
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private double price;
    private int quantity;                    // stock in hand

    public Product() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
```

#### `src/main/java/com/example/erp/ProductController.java`

```java
package com.example.erp;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository products;

    public ProductController(ProductRepository products) { this.products = products; }

    @GetMapping
    public List<Product> all() { return products.findAll(); }

    @GetMapping("/{id}")
    public Product one(@PathVariable Long id) {
        return products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@RequestBody Product p) {
        p.setId(null);
        return products.save(p);
    }

    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @RequestBody Product in) {
        Product p = one(id);
        p.setName(in.getName());
        p.setPrice(in.getPrice());
        p.setQuantity(in.getQuantity());
        return products.save(p);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { products.delete(one(id)); }
}
```

#### `src/main/java/com/example/erp/ProductRepository.java`

```java
package com.example.erp;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> { }
```

#### `src/main/java/com/example/erp/Sale.java`

```java
package com.example.erp;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Sale {                          // SALES
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long productId;
    private String productName;
    private int quantity;
    private double totalAmount;
    private LocalDate saleDate;

    public Sale() { }
    public Sale(Long productId, String productName, int quantity, double totalAmount, LocalDate saleDate) {
        this.productId = productId; this.productName = productName;
        this.quantity = quantity; this.totalAmount = totalAmount; this.saleDate = saleDate;
    }

    public Long getId() { return id; }
    public Long getProductId() { return productId; }
    public String getProductName() { return productName; }
    public int getQuantity() { return quantity; }
    public double getTotalAmount() { return totalAmount; }
    public LocalDate getSaleDate() { return saleDate; }
}
```

#### `src/main/java/com/example/erp/SaleController.java`

```java
package com.example.erp;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sales")
public class SaleController {

    public record SaleRequest(Long productId, int quantity) { }

    private final SaleService service;
    private final SaleRepository sales;

    public SaleController(SaleService service, SaleRepository sales) {
        this.service = service;
        this.sales = sales;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Sale sell(@RequestBody SaleRequest req) {
        return service.sell(req.productId(), req.quantity());
    }

    @GetMapping
    public List<Sale> all() { return sales.findAll(); }
}
```

#### `src/main/java/com/example/erp/SaleRepository.java`

```java
package com.example.erp;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SaleRepository extends JpaRepository<Sale, Long> { }
```

#### `src/main/java/com/example/erp/SaleService.java`

```java
package com.example.erp;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SaleService {

    private final ProductRepository products;
    private final SaleRepository sales;

    public SaleService(ProductRepository products, SaleRepository sales) {
        this.products = products;
        this.sales = sales;
    }

    // One transaction: reduce stock + record sale (both succeed or both roll back)
    @Transactional
    public Sale sell(Long productId, int quantity) {
        if (quantity <= 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Quantity must be positive");

        Product p = products.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        if (p.getQuantity() < quantity)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Insufficient stock. Available: " + p.getQuantity());

        p.setQuantity(p.getQuantity() - quantity);
        products.save(p);

        double total = p.getPrice() * quantity;
        return sales.save(new Sale(p.getId(), p.getName(), quantity, total, LocalDate.now()));
    }
}
```

**Run:**

```bash
cd erp
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started ErpApplication in ... seconds` when it is ready.

**Test:**

```bash
curl -s -X POST localhost:8080/api/products -H "Content-Type: application/json" -d '{"name":"Laptop","price":50000,"quantity":10}'
curl -s -X POST localhost:8080/api/products -H "Content-Type: application/json" -d '{"name":"Mouse","price":500,"quantity":100}'
curl -s -X POST localhost:8080/api/sales -H "Content-Type: application/json" -d '{"productId":1,"quantity":3}'
curl -s localhost:8080/api/products/1          # quantity is now 7
curl -s -X POST localhost:8080/api/sales -H "Content-Type: application/json" -d '{"productId":1,"quantity":50}'   # 400 insufficient stock
curl -s localhost:8080/api/sales
curl -s localhost:8080/api/finance/summary
```

Expected summary after the first sale: `{"totalRevenue":150000.0,"numberOfSales":1,"inventoryValue":400000.0}` (4 lakh = 7 x 50000 + 100 x 500).

**Viva:**
- What does `@Transactional` guarantee? How is it implemented? (AOP proxy)
- Why is the business logic in a `@Service` and not in the controller? (layered architecture)
- What is the difference between `@Component`, `@Service`, `@Repository`?
- How would you split this ERP into microservices? (inventory, sales, finance - leads into Assignment 6)

---

## Q2. Employee Microservice with a flat file

**Problem:** Write a Java program to implement a microservice that accepts the details of an Employee (Eno, Ename, Designation, DeptName, Salary) from the user and stores them in a flat file.

**Idea:** A small Spring Boot REST service **without a database**. Each employee is written as one line `eno|ename|designation|deptName|salary` to `employees.txt`. Endpoints: add, list all, get by number, list by department (reused in Assignment 6).

**Spring Initializr:** Maven, Java 17, Artifact `employee-service`, Package `com.example.empfile`, Dependencies: **Spring Web** only

**Project structure:**

```text
employee-service/
├── src/main/
│   ├── java/com/example/empfile/
│   │   ├── Employee.java
│   │   ├── EmployeeController.java
│   │   ├── EmployeeFileRepository.java
│   │   └── EmployeeServiceApplication.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a5b2-employee-service/`):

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
spring.application.name=employee-service
server.port=8082
# flat file is created in the project folder on first POST
employee.file=employees.txt

# show the reason text of ResponseStatusException in the JSON error body
server.error.include-message=always
```

#### `src/main/java/com/example/empfile/EmployeeServiceApplication.java`

```java
package com.example.empfile;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class EmployeeServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeServiceApplication.class, args);
    }
}
```

#### `src/main/java/com/example/empfile/Employee.java`

```java
package com.example.empfile;

public record Employee(int eno, String ename, String designation, String deptName, double salary) { }
```

#### `src/main/java/com/example/empfile/EmployeeController.java`

```java
package com.example.empfile;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeFileRepository repository;

    public EmployeeController(EmployeeFileRepository repository) { this.repository = repository; }

    // Accept employee details from the user and store them in the flat file
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee add(@RequestBody Employee e) {
        if (e.ename() == null || e.ename().isBlank() || e.designation() == null
                || e.deptName() == null || e.salary() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All fields are required");

        boolean exists = repository.findAll().stream().anyMatch(x -> x.eno() == e.eno());
        if (exists)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee number already exists");

        repository.save(e);
        return e;
    }

    @GetMapping
    public List<Employee> all() { return repository.findAll(); }

    @GetMapping("/{eno}")
    public Employee one(@PathVariable int eno) {
        return repository.findAll().stream().filter(x -> x.eno() == eno).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    // Used again in Assignment 6: all employees of one department
    @GetMapping("/dept/{deptName}")
    public List<Employee> byDepartment(@PathVariable String deptName) {
        return repository.findAll().stream()
                .filter(x -> x.deptName().equalsIgnoreCase(deptName))
                .toList();
    }
}
```

#### `src/main/java/com/example/empfile/EmployeeFileRepository.java`

```java
package com.example.empfile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

// Stores each employee as one line:  eno|ename|designation|deptName|salary
@Repository
public class EmployeeFileRepository {

    private final Path file;

    public EmployeeFileRepository(@Value("${employee.file:employees.txt}") String fileName) {
        this.file = Path.of(fileName);
    }

    public synchronized void save(Employee e) {
        String line = e.eno() + "|" + clean(e.ename()) + "|" + clean(e.designation()) + "|"
                    + clean(e.deptName()) + "|" + e.salary() + System.lineSeparator();
        try {
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    public synchronized List<Employee> findAll() {
        List<Employee> list = new ArrayList<>();
        if (!Files.exists(file)) return list;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] p = line.split("\\|");
                list.add(new Employee(Integer.parseInt(p[0]), p[1], p[2], p[3], Double.parseDouble(p[4])));
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return list;
    }

    private String clean(String s) { return s.replace("|", "/").trim(); }
}
```

**Run:**

```bash
cd employee-service
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started EmployeeServiceApplication in ... seconds` when it is ready.
This service runs on port **8082**.

**Test:**

```bash
curl -s -X POST localhost:8082/employees -H "Content-Type: application/json" \
  -d '{"eno":101,"ename":"Amit Patil","designation":"Developer","deptName":"IT","salary":55000}'
curl -s -X POST localhost:8082/employees -H "Content-Type: application/json" \
  -d '{"eno":102,"ename":"Sneha Kale","designation":"Tester","deptName":"QA","salary":48000}'
curl -s localhost:8082/employees
curl -s localhost:8082/employees/101
curl -s localhost:8082/employees/dept/IT
cat employees.txt
```

`cat employees.txt` (in the project folder) shows:

```text
101|Amit Patil|Developer|IT|55000.0
102|Sneha Kale|Tester|QA|48000.0
```

Posting `eno` 101 again returns `409 Conflict`.

**Viva:**
- What is a microservice? How is it different from a monolith?
- Why `synchronized` in the file repository? (two requests writing at once)
- What is a flat file? Why is a database better in real systems?
- What does `@Value("${employee.file:employees.txt}")` do? (reads a property, with default)
- Why is `Employee` a `record`? (immutable data carrier; Jackson can map JSON to it)

---
