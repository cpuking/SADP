# Assignment 1: SOLID Principles and MVC - Set A

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Q1 of Set A (MVC) is a web project with its own setup further down. All other programs here are single-file.
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. MVC Calculator (Servlet + JSP)

**Problem:** Web-based calculator (add, subtract, multiply, divide) using the MVC pattern: `CalculatorModel` (no-argument operations), a JSP view, and a `CalculatorController` servlet.

**Idea:** Three separate jobs.
- **Model** (`CalculatorModel`): stores `num1`, `num2`, `result` and has `add() subtract() multiply() divide()` - no arguments, no HTML, no servlet code.
- **View** (`calculator.jsp`): form + result area only. No calculation logic.
- **Controller** (`CalculatorController`): reads request parameters -> creates the model -> calls the operation -> puts the result in the request -> forwards to the JSP.

**Flow:**

```text
Browser --POST /calculate (num1, num2, operation)--> Controller
Controller --> new CalculatorModel(); setNum1/2; add()/subtract()/...
Controller --request.setAttribute("result", ...)--> forward --> calculator.jsp
calculator.jsp --HTML with result--> Browser
```

**Setup (Eclipse for Enterprise Java + Tomcat 9):**

1. Download Apache **Tomcat 9** (it uses `javax.servlet`; Tomcat 10+ uses `jakarta.servlet`, see the note below).
2. Eclipse -> File -> New -> **Dynamic Web Project**. Name: `Calculator`. Target runtime: New Runtime -> Apache Tomcat v9.0 -> select the Tomcat folder. Dynamic web module version: 4.0. Finish.
3. Create packages `model` and `controller` in `src/main/java`, then the two Java files below.
4. Create `calculator.jsp` in `src/main/webapp`.
5. Right click project -> **Run As -> Run on Server** -> Tomcat 9 -> Finish.
6. Open `http://localhost:8080/Calculator/calculator.jsp`

> **Tomcat 10 or newer?** Replace every `javax.servlet` with `jakarta.servlet` in the controller. Nothing else changes.
> **Can't run?** Right click project -> Properties -> Targeted Runtimes must have Tomcat ticked; Project -> Clean; check `Servers` view that port 8080 is free.

**Files:**

#### `src/main/java/model/CalculatorModel.java`

```java
package model;

// MODEL: holds data + business logic. Knows nothing about HTML/servlets.
public class CalculatorModel {
    private double num1;
    private double num2;
    private double result;

    public void setNum1(double num1) { this.num1 = num1; }
    public void setNum2(double num2) { this.num2 = num2; }
    public double getNum1()   { return num1; }
    public double getNum2()   { return num2; }
    public double getResult() { return result; }

    // operations take NO arguments: they work on the stored operands
    public void add()      { result = num1 + num2; }
    public void subtract() { result = num1 - num2; }
    public void multiply() { result = num1 * num2; }
    public void divide() {
        if (num2 == 0) throw new ArithmeticException("Cannot divide by zero");
        result = num1 / num2;
    }
}
```

#### `src/main/java/controller/CalculatorController.java`

```java
package controller;

import java.io.IOException;

import javax.servlet.RequestDispatcher;          // Tomcat 10+/Jakarta EE 9+: use jakarta.servlet.*
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import model.CalculatorModel;

// CONTROLLER: receives request -> talks to Model -> picks the View
@WebServlet("/calculate")
public class CalculatorController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        forward(req, resp);                       // just show the empty form
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String op = req.getParameter("operation");
        CalculatorModel model = new CalculatorModel();

        try {
            model.setNum1(Double.parseDouble(req.getParameter("num1")));
            model.setNum2(Double.parseDouble(req.getParameter("num2")));

            switch (op) {
                case "add":      model.add();      break;
                case "subtract": model.subtract(); break;
                case "multiply": model.multiply(); break;
                case "divide":   model.divide();   break;
                default: throw new IllegalArgumentException("Unknown operation");
            }
            req.setAttribute("result", model.getResult());
            req.setAttribute("num1", model.getNum1());
            req.setAttribute("num2", model.getNum2());
            req.setAttribute("operation", op);
        } catch (NumberFormatException e) {
            req.setAttribute("error", "Please enter valid numbers");
        } catch (ArithmeticException | IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        }
        forward(req, resp);
    }

    private void forward(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        RequestDispatcher rd = req.getRequestDispatcher("/calculator.jsp");   // the VIEW
        rd.forward(req, resp);
    }
}
```

#### `src/main/webapp/calculator.jsp`

```html
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
  <meta charset="UTF-8">
  <title>MVC Calculator</title>
  <style>
    body { font-family: Arial, sans-serif; margin: 40px; }
    input { padding: 6px; margin: 4px; }
    button { padding: 6px 14px; font-size: 16px; }
    .result { margin-top: 15px; font-size: 20px; color: green; }
    .error  { margin-top: 15px; font-size: 18px; color: red; }
  </style>
</head>
<body>
  <h2>Calculator (MVC)</h2>

  <!-- VIEW: only collects input and displays output. No logic here. -->
  <form action="calculate" method="post">
    <input type="number" step="any" name="num1" value="${num1}" placeholder="First number" required>
    <input type="number" step="any" name="num2" value="${num2}" placeholder="Second number" required>
    <br>
    <button type="submit" name="operation" value="add">+</button>
    <button type="submit" name="operation" value="subtract">-</button>
    <button type="submit" name="operation" value="multiply">*</button>
    <button type="submit" name="operation" value="divide">/</button>
  </form>

  <div class="result">${not empty result ? "Result = " : ""}${result}</div>
  <div class="error">${error}</div>
</body>
</html>
```

**Test cases:**

| num1 | num2 | button | shown |
|---|---|---|---|
| 10 | 5 | + | Result = 15.0 |
| 10 | 5 | - | Result = 5.0 |
| 10 | 5 | * | Result = 50.0 |
| 10 | 4 | / | Result = 2.5 |
| 10 | 0 | / | Cannot divide by zero |

> The Model class alone was compile-checked against the servlet API and its operations were run (10+4=14, /=2.5, divide by 0 throws). The servlet/JSP pair was compile-checked but not deployed on a Tomcat here, so do one quick run at home.

**Viva:**
- What are the three components of MVC and what does each do?
- Why must the Model not know about the View? (reuse, testing, separation of concerns)
- Why does the controller use `forward` and not `redirect`? (request attributes stay available to the JSP)
- Is MVC a GoF pattern? (No - architectural pattern.) Which GoF pattern is hidden inside MVC? (Observer: model notifies views; Strategy: controller)

---

## Q2. Open/Closed Principle - Shapes

**Problem:** A Shape class has calculate_area(). Add a new shape (Triangle) without modifying the existing Shape class or its users. Use an abstract base class with Circle, Square (and Triangle).

**Idea:** `Shape` is abstract with an abstract `calculateArea()`. Each shape implements it. `AreaCalculator` works on any `Shape`, so a new `Triangle` is added without touching existing classes: **open for extension, closed for modification**.

**File:** `Main.java`

```java
import java.util.*;

// Abstraction: closed for modification, open for extension
abstract class Shape {
    abstract double calculateArea();
    abstract String getName();
}

class Circle extends Shape {
    private final double radius;
    Circle(double radius) { this.radius = radius; }
    double calculateArea() { return Math.PI * radius * radius; }
    String getName() { return "Circle"; }
}

class Square extends Shape {
    private final double side;
    Square(double side) { this.side = side; }
    double calculateArea() { return side * side; }
    String getName() { return "Square"; }
}

// NEW shape added later: no existing class is modified
class Triangle extends Shape {
    private final double base, height;
    Triangle(double base, double height) { this.base = base; this.height = height; }
    double calculateArea() { return 0.5 * base * height; }
    String getName() { return "Triangle"; }
}

// Client: works with ANY Shape, never needs an if/else on type
class AreaCalculator {
    double totalArea(List<Shape> shapes) {
        double total = 0;
        for (Shape s : shapes) total += s.calculateArea();
        return total;
    }
}

public class Main {
    public static void main(String[] args) {
        List<Shape> shapes = new ArrayList<>();
        shapes.add(new Circle(5));
        shapes.add(new Square(4));
        shapes.add(new Triangle(6, 3));       // extension, no modification

        for (Shape s : shapes)
            System.out.printf("%-8s area = %.2f%n", s.getName(), s.calculateArea());
        System.out.printf("Total area = %.2f%n", new AreaCalculator().totalArea(shapes));
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Circle   area = 78.54
Square   area = 16.00
Triangle area = 9.00
Total area = 103.54
```

**Viva:**
- State the Open/Closed Principle. (open for extension, closed for modification)
- What would the code look like if it *violated* OCP? (a big if/else on shape type inside the calculator)
- Which OOP features make OCP possible? (abstraction, polymorphism)
- Which design patterns support OCP? (Strategy, Decorator, Factory)

---
