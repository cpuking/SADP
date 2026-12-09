# Assignment 2: Creational Design Patterns - Set A

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Factory Method - Pizza Store

**Problem:** Implement Factory Method for a Pizza Store with createPizza(), orderPizza(), prepare(), bake(), cut(), box(). Create NYStyleCheesePizza, ChicagoStyleCheesePizza etc.

**Idea:** `PizzaStore.createPizza()` is the factory method; subclasses (`NYPizzaStore`, `ChicagoPizzaStore`) decide which concrete pizza to create. `orderPizza()` is fixed and uses only the abstract `Pizza`.

**File:** `Main.java`

```java
import java.util.*;

abstract class Pizza {
    String name, dough, sauce;
    List<String> toppings = new ArrayList<>();

    void prepare() {
        System.out.println("Preparing " + name);
        System.out.println("Tossing " + dough + "...");
        System.out.println("Adding " + sauce + "...");
        for (String t : toppings) System.out.println("  Topping: " + t);
    }
    void bake() { System.out.println("Bake for 25 minutes at 350"); }
    void cut()  { System.out.println("Cutting the pizza into diagonal slices"); }
    void box()  { System.out.println("Place pizza in official PizzaStore box"); }
    String getName() { return name; }
}

class NYStyleCheesePizza extends Pizza {
    NYStyleCheesePizza() {
        name = "NY Style Sauce and Cheese Pizza";
        dough = "Thin Crust Dough";
        sauce = "Marinara Sauce";
        toppings.add("Grated Reggiano Cheese");
    }
}

class NYStyleVeggiePizza extends Pizza {
    NYStyleVeggiePizza() {
        name = "NY Style Veggie Pizza";
        dough = "Thin Crust Dough";
        sauce = "Marinara Sauce";
        toppings.add("Onion");
        toppings.add("Mushroom");
    }
}

class ChicagoStyleCheesePizza extends Pizza {
    ChicagoStyleCheesePizza() {
        name = "Chicago Style Deep Dish Cheese Pizza";
        dough = "Extra Thick Crust Dough";
        sauce = "Plum Tomato Sauce";
        toppings.add("Shredded Mozzarella Cheese");
    }
    @Override void cut() { System.out.println("Cutting the pizza into square slices"); }
}

class ChicagoStyleVeggiePizza extends Pizza {
    ChicagoStyleVeggiePizza() {
        name = "Chicago Style Deep Dish Veggie Pizza";
        dough = "Extra Thick Crust Dough";
        sauce = "Plum Tomato Sauce";
        toppings.add("Black Olives");
        toppings.add("Spinach");
    }
    @Override void cut() { System.out.println("Cutting the pizza into square slices"); }
}

// Creator: orderPizza() is the template; createPizza() is the FACTORY METHOD
abstract class PizzaStore {
    abstract Pizza createPizza(String type);

    Pizza orderPizza(String type) {
        Pizza pizza = createPizza(type);
        System.out.println("--- Making a " + pizza.getName() + " ---");
        pizza.prepare();
        pizza.bake();
        pizza.cut();
        pizza.box();
        return pizza;
    }
}

class NYPizzaStore extends PizzaStore {
    Pizza createPizza(String type) {
        if (type.equals("cheese")) return new NYStyleCheesePizza();
        if (type.equals("veggie")) return new NYStyleVeggiePizza();
        return null;
    }
}

class ChicagoPizzaStore extends PizzaStore {
    Pizza createPizza(String type) {
        if (type.equals("cheese")) return new ChicagoStyleCheesePizza();
        if (type.equals("veggie")) return new ChicagoStyleVeggiePizza();
        return null;
    }
}

public class Main {
    public static void main(String[] args) {
        PizzaStore nyStore = new NYPizzaStore();
        PizzaStore chicagoStore = new ChicagoPizzaStore();

        Pizza p = nyStore.orderPizza("cheese");
        System.out.println("Ethan ordered a " + p.getName() + "\n");

        p = chicagoStore.orderPizza("cheese");
        System.out.println("Joel ordered a " + p.getName() + "\n");

        nyStore.orderPizza("veggie");
        System.out.println();
        chicagoStore.orderPizza("veggie");
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
--- Making a NY Style Sauce and Cheese Pizza ---
Preparing NY Style Sauce and Cheese Pizza
Tossing Thin Crust Dough...
Adding Marinara Sauce...
  Topping: Grated Reggiano Cheese
Bake for 25 minutes at 350
Cutting the pizza into diagonal slices
Place pizza in official PizzaStore box
Ethan ordered a NY Style Sauce and Cheese Pizza

--- Making a Chicago Style Deep Dish Cheese Pizza ---
Preparing Chicago Style Deep Dish Cheese Pizza
Tossing Extra Thick Crust Dough...
Adding Plum Tomato Sauce...
  Topping: Shredded Mozzarella Cheese
Bake for 25 minutes at 350
Cutting the pizza into square slices
Place pizza in official PizzaStore box
Joel ordered a Chicago Style Deep Dish Cheese Pizza

--- Making a NY Style Veggie Pizza ---
Preparing NY Style Veggie Pizza
Tossing Thin Crust Dough...
Adding Marinara Sauce...
  Topping: Onion
  Topping: Mushroom
Bake for 25 minutes at 350
Cutting the pizza into diagonal slices
Place pizza in official PizzaStore box

--- Making a Chicago Style Deep Dish Veggie Pizza ---
Preparing Chicago Style Deep Dish Veggie Pizza
Tossing Extra Thick Crust Dough...
Adding Plum Tomato Sauce...
  Topping: Black Olives
  Topping: Spinach
Bake for 25 minutes at 350
Cutting the pizza into square slices
Place pizza in official PizzaStore box
```

**Viva:**
- What is the Factory Method pattern? (subclass decides which class to instantiate)
- Which method is the factory method here? (`createPizza`)
- Factory Method vs Abstract Factory? (one product vs families of products)
- Which SOLID principle does it support? (Open/Closed, Dependency Inversion)

---

## Q2. Singleton - DatabaseConnection (thread-safe)

**Problem:** Create DatabaseConnection using Singleton with getConnection() returning a single instance, even if many threads access it.

**Idea:** Private constructor + `static volatile` instance + double-checked locking inside `synchronized`. Only one object is ever created.

**File:** `Main.java`

```java
class DatabaseConnection {
    // volatile -> safe publication of the instance across threads
    private static volatile DatabaseConnection instance;

    private DatabaseConnection() {            // private constructor
        System.out.println("Creating the ONE and only DatabaseConnection...");
    }

    // Double-checked locking
    public static DatabaseConnection getConnection() {
        if (instance == null) {                          // 1st check (no lock)
            synchronized (DatabaseConnection.class) {
                if (instance == null) {                  // 2nd check (with lock)
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    public void query(String sql) {
        System.out.println("Executing: " + sql);
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Runnable task = () -> {
            DatabaseConnection c = DatabaseConnection.getConnection();
            System.out.println(Thread.currentThread().getName()
                    + " got instance hash = " + System.identityHashCode(c));
        };

        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(task, "Thread-" + (i + 1));
            threads[i].start();
        }
        for (Thread t : threads) t.join();

        DatabaseConnection.getConnection().query("SELECT * FROM students");
        System.out.println("Same object? " +
            (DatabaseConnection.getConnection() == DatabaseConnection.getConnection()));
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Creating the ONE and only DatabaseConnection...
Thread-2 got instance hash = 786867626
Thread-1 got instance hash = 786867626
Thread-3 got instance hash = 786867626
Thread-5 got instance hash = 786867626
Thread-4 got instance hash = 786867626
Executing: SELECT * FROM students
Same object? true
```

> Note: Thread order and the hash number will be different on every run; what matters is that **all hashes are equal** and the constructor message prints **once**.

**Viva:**
- Why is the constructor private?
- Why `volatile`? (visibility / prevents half-constructed object being seen)
- What is double-checked locking? (check null, lock, check null again)
- Other ways to make a thread-safe singleton? (eager init, synchronized method, Bill Pugh holder, enum)

---

## Q3. Abstract Factory - Mobile Phone (photo + video)

**Problem:** Implement Abstract Factory for mobile phone functionality such as taking a photo and recording a video.

**Idea:** `MobileFactory` creates a *family* of related products (`PhotoCapture` + `VideoRecorder`). `AndroidFactory` and `IPhoneFactory` each create a matching family. The client `MobilePhone` knows only interfaces.

**File:** `Main.java`

```java
// ----- Abstract Products -----
interface PhotoCapture { void takePhoto(); }
interface VideoRecorder { void recordVideo(); }

// ----- Concrete Products: Android family -----
class AndroidPhotoCapture implements PhotoCapture {
    public void takePhoto() { System.out.println("Android: photo taken with 108MP camera"); }
}
class AndroidVideoRecorder implements VideoRecorder {
    public void recordVideo() { System.out.println("Android: recording 4K video"); }
}

// ----- Concrete Products: iPhone family -----
class IPhonePhotoCapture implements PhotoCapture {
    public void takePhoto() { System.out.println("iPhone: photo taken with 48MP camera"); }
}
class IPhoneVideoRecorder implements VideoRecorder {
    public void recordVideo() { System.out.println("iPhone: recording Cinematic video"); }
}

// ----- Abstract Factory -----
interface MobileFactory {
    PhotoCapture createPhotoCapture();
    VideoRecorder createVideoRecorder();
}

// ----- Concrete Factories -----
class AndroidFactory implements MobileFactory {
    public PhotoCapture createPhotoCapture() { return new AndroidPhotoCapture(); }
    public VideoRecorder createVideoRecorder() { return new AndroidVideoRecorder(); }
}
class IPhoneFactory implements MobileFactory {
    public PhotoCapture createPhotoCapture() { return new IPhonePhotoCapture(); }
    public VideoRecorder createVideoRecorder() { return new IPhoneVideoRecorder(); }
}

// ----- Client: knows only the abstract types -----
class MobilePhone {
    private final PhotoCapture photo;
    private final VideoRecorder video;
    MobilePhone(MobileFactory factory) {
        photo = factory.createPhotoCapture();
        video = factory.createVideoRecorder();
    }
    void useCamera() { photo.takePhoto(); video.recordVideo(); }
}

public class Main {
    public static void main(String[] args) {
        System.out.println("== Android phone ==");
        new MobilePhone(new AndroidFactory()).useCamera();
        System.out.println("== iPhone ==");
        new MobilePhone(new IPhoneFactory()).useCamera();
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
== Android phone ==
Android: photo taken with 108MP camera
Android: recording 4K video
== iPhone ==
iPhone: photo taken with 48MP camera
iPhone: recording Cinematic video
```

**Viva:**
- Define Abstract Factory. (interface to create families of related objects without naming concrete classes)
- Who are the abstract products and concrete products here?
- How to add a new brand (e.g. Samsung)? (new factory + new products, no change in client)
- Abstract Factory vs Factory Method?

---
