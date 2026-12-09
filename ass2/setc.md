# Assignment 2: Creational Design Patterns - Set C

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Singleton - LoggerService

**Problem:** Create singleton class LoggerService with a private constructor and a public static method to get the instance.

**Idea:** One shared logger used by all modules; `getInstance()` is `static synchronized`.

**File:** `Main.java`

```java
import java.text.SimpleDateFormat;
import java.util.*;

class LoggerService {
    private static LoggerService instance;                 // single instance
    private final List<String> logs = new ArrayList<>();

    private LoggerService() { }                            // private constructor

    public static synchronized LoggerService getInstance() {   // public static accessor
        if (instance == null) instance = new LoggerService();
        return instance;
    }

    public void log(String level, String msg) {
        String time = new SimpleDateFormat("HH:mm:ss").format(new Date());
        String line = "[" + time + "] " + level + ": " + msg;
        logs.add(line);
        System.out.println(line);
    }
    public void info(String m)  { log("INFO", m); }
    public void error(String m) { log("ERROR", m); }
    public int count() { return logs.size(); }
}

class LoginModule   { void login()  { LoggerService.getInstance().info("User logged in"); } }
class PaymentModule { void pay()    { LoggerService.getInstance().error("Payment failed"); } }

public class Main {
    public static void main(String[] args) {
        new LoginModule().login();
        new PaymentModule().pay();

        LoggerService a = LoggerService.getInstance();
        LoggerService b = LoggerService.getInstance();
        System.out.println("a == b ? " + (a == b));
        System.out.println("Total log entries: " + a.count());
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
[14:37:11] INFO: User logged in
[14:37:11] ERROR: Payment failed
a == b ? true
Total log entries: 2
```

> Note: Timestamps will differ on your machine.

**Viva:**
- Real-life uses of Singleton? (logger, config, connection pool, cache)
- Disadvantages of Singleton? (global state, hard to unit-test)
- How can reflection or serialization break a Singleton?

---

## Q2. Prototype - Shape clone()

**Problem:** Implement a Shape interface with clone(). Create Circle and Rectangle implementing it. Use Prototype to create new instances by cloning existing objects.

**Idea:** Each shape knows how to copy itself via a copy constructor, so the client never needs the concrete class to make a copy. Changing the clone does not change the original.

**File:** `Main.java`

```java
import java.util.*;

interface Shape {
    Shape clone();          // prototype method
    void draw();
}

class Circle implements Shape {
    private int radius;
    private String color;
    Circle(int radius, String color) { this.radius = radius; this.color = color; }
    Circle(Circle other) { this(other.radius, other.color); }   // copy constructor
    void setColor(String c) { color = c; }
    public Shape clone() { return new Circle(this); }
    public void draw() { System.out.println("Circle   r=" + radius + " color=" + color + " @" + System.identityHashCode(this)); }
}

class Rectangle implements Shape {
    private int width, height;
    private String color;
    Rectangle(int w, int h, String color) { width = w; height = h; this.color = color; }
    Rectangle(Rectangle other) { this(other.width, other.height, other.color); }
    void setColor(String c) { color = c; }
    public Shape clone() { return new Rectangle(this); }
    public void draw() { System.out.println("Rectangle " + width + "x" + height + " color=" + color + " @" + System.identityHashCode(this)); }
}

public class Main {
    public static void main(String[] args) {
        Circle c1 = new Circle(10, "Red");
        Rectangle r1 = new Rectangle(4, 6, "Blue");

        Circle c2 = (Circle) c1.clone();
        Rectangle r2 = (Rectangle) r1.clone();
        c2.setColor("Green");          // changing the clone does NOT affect the original
        r2.setColor("Yellow");

        c1.draw(); c2.draw();
        r1.draw(); r2.draw();
        System.out.println("c1 == c2 ? " + (c1 == c2));
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Circle   r=10 color=Red @2018699554
Circle   r=10 color=Green @1259475182
Rectangle 4x6 color=Blue @1300109446
Rectangle 4x6 color=Yellow @804564176
c1 == c2 ? false
```

> Note: The `@number` after each shape is its identity hash and will differ on your machine.

**Viva:**
- When is Prototype useful? (object creation is costly; many similar objects)
- Shallow copy vs deep copy?
- What is `Cloneable` and `Object.clone()` in Java?

---
