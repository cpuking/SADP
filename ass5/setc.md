# Assignment 5: Spring Framework - Set C

> First read `setup.md` (JDK 17, creating the project, running, testing, troubleshooting).
> Read it: `curl -s https://raw.githubusercontent.com/cpuking/SADP/main/ass5/setup.md | less`
> Complete ready-to-open Maven projects are in `projects/`.

---

## Q1. Simple Inventory System (Spring MVC + Thymeleaf)

**Problem:** Design a simple inventory system using the Spring Framework.

**Idea:** Classic **server-side MVC** (this time with real web pages, not JSON). Model = `Item` entity, View = Thymeleaf templates (`items.html`, `item-form.html`), Controller = `ItemController` returning view names. Full CRUD: list, add, edit, delete.

**Spring Initializr:** Maven, Java 17, Artifact `inventory`, Package `com.example.inventory`, Dependencies: **Spring Web, Thymeleaf, Spring Data JPA, H2 Database**

**Project structure:**

```text
inventory/
├── src/main/
│   ├── java/com/example/inventory/
│   │   ├── InventoryApplication.java
│   │   ├── Item.java
│   │   ├── ItemController.java
│   │   └── ItemRepository.java
│   └── resources/
│       ├── templates/
│       │   ├── item-form.html
│       │   └── items.html
│       └── application.properties
└── pom.xml
```

**`pom.xml`** - only the `<dependencies>` block differs between projects (full template in `setup.md`; the complete ready `pom.xml` is in `projects/a5c1-inventory/`):

```xml
  <dependencies>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
      <groupId>org.springframework.boot</groupId>
      <artifactId>spring-boot-starter-thymeleaf</artifactId>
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
spring.application.name=inventory
server.port=8080
spring.datasource.url=jdbc:h2:mem:invdb
spring.jpa.hibernate.ddl-auto=update
spring.h2.console.enabled=true
```

#### `src/main/java/com/example/inventory/InventoryApplication.java`

```java
package com.example.inventory;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class InventoryApplication {
    public static void main(String[] args) {
        SpringApplication.run(InventoryApplication.class, args);
    }
}
```

#### `src/main/java/com/example/inventory/Item.java`

```java
package com.example.inventory;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Item {                           // MODEL
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    private int quantity;
    private double price;

    public Item() { }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
```

#### `src/main/java/com/example/inventory/ItemController.java`

```java
package com.example.inventory;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller                                   // CONTROLLER (returns view names, not JSON)
public class ItemController {

    private final ItemRepository repository;

    public ItemController(ItemRepository repository) { this.repository = repository; }

    @GetMapping("/")
    public String home() { return "redirect:/items"; }

    @GetMapping("/items")
    public String list(Model model) {
        model.addAttribute("items", repository.findAll());
        return "items";                                   // templates/items.html
    }

    @GetMapping("/items/new")
    public String newForm(Model model) {
        model.addAttribute("item", new Item());
        return "item-form";
    }

    @PostMapping("/items")
    public String save(@ModelAttribute Item item) {       // used for both create and update
        repository.save(item);
        return "redirect:/items";
    }

    @GetMapping("/items/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("item", repository.findById(id).orElseThrow());
        return "item-form";
    }

    @GetMapping("/items/delete/{id}")
    public String delete(@PathVariable Long id) {
        repository.deleteById(id);
        return "redirect:/items";
    }
}
```

#### `src/main/java/com/example/inventory/ItemRepository.java`

```java
package com.example.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> { }
```

#### `src/main/resources/templates/item-form.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
  <meta charset="UTF-8">
  <title>Item Form</title>
  <style>
    body { font-family: Arial; margin: 30px; }
    label { display: block; margin-top: 10px; }
    input { padding: 6px; width: 250px; }
    button { margin-top: 15px; padding: 6px 16px; }
  </style>
</head>
<body>
  <h2 th:text="${item.id == null} ? 'Add Item' : 'Edit Item'">Item</h2>

  <form th:action="@{/items}" th:object="${item}" method="post">
    <input type="hidden" th:field="*{id}">

    <label>Name</label>
    <input type="text" th:field="*{name}" required>

    <label>Quantity</label>
    <input type="number" th:field="*{quantity}" min="0" required>

    <label>Price</label>
    <input type="number" step="0.01" th:field="*{price}" min="0" required>

    <br>
    <button type="submit">Save</button>
    <a th:href="@{/items}">Cancel</a>
  </form>
</body>
</html>
```

#### `src/main/resources/templates/items.html`

```html
<!DOCTYPE html>
<html xmlns:th="http://www.thymeleaf.org">
<head>
  <meta charset="UTF-8">
  <title>Inventory</title>
  <style>
    body { font-family: Arial; margin: 30px; }
    table { border-collapse: collapse; width: 70%; }
    th, td { border: 1px solid #999; padding: 8px; text-align: left; }
    th { background: #eee; }
    a.btn { padding: 5px 10px; background: #0066cc; color: white; text-decoration: none; }
  </style>
</head>
<body>
  <h2>Inventory</h2>
  <p><a class="btn" th:href="@{/items/new}">+ Add Item</a></p>

  <table>
    <tr><th>ID</th><th>Name</th><th>Quantity</th><th>Price</th><th>Actions</th></tr>
    <tr th:each="item : ${items}">
      <td th:text="${item.id}"></td>
      <td th:text="${item.name}"></td>
      <td th:text="${item.quantity}"></td>
      <td th:text="${item.price}"></td>
      <td>
        <a th:href="@{/items/edit/{id}(id=${item.id})}">Edit</a> |
        <a th:href="@{/items/delete/{id}(id=${item.id})}"
           onclick="return confirm('Delete this item?')">Delete</a>
      </td>
    </tr>
  </table>
</body>
</html>
```

**Run:**

```bash
cd inventory
mvn spring-boot:run          # or in Eclipse/STS: right click project -> Run As -> Spring Boot App
```
Console ends with `Started InventoryApplication in ... seconds` when it is ready.
Open `http://localhost:8080/` in the browser.

**Try:** click *+ Add Item* -> fill `Keyboard`, `25`, `750` -> Save -> it appears in the table -> Edit changes the quantity -> Delete asks for confirmation.

**Viva:**
- Which is the Model, View and Controller here?
- Difference between `@Controller` and `@RestController`? What does returning `"items"` mean? (view name resolved to `templates/items.html`)
- What does `th:object` / `th:field` do? (binds the form to the `Item` object)
- Why the hidden `id` field in the form? (so the same POST handler updates an existing row)
- What does `redirect:/items` do and why after a POST? (avoid double submission - Post/Redirect/Get)

---
