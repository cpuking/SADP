# Assignment 3: Structural Design Patterns - Set B

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Adapter - HeartModel to BeatModel

**Problem:** Implement Adapter pattern to adapt HeartModel to BeatModel.

**Idea:** The client (`DJView`) expects `BeatModelInterface`. `HeartAdapter` implements it and forwards `getBPM()` to `HeartModel.getHeartRate()`.

**File:** `Main.java`

```java
// ----- Target interface (what the client / controller expects) -----
interface BeatModelInterface {
    void initialize();
    void on();
    void off();
    void setBPM(int bpm);
    int getBPM();
}

// ----- Adaptee (incompatible interface) -----
interface HeartModelInterface {
    int getHeartRate();
}
class HeartModel implements HeartModelInterface {
    private int rate = 72;
    public int getHeartRate() { return rate; }
}

// ----- Adapter: adapts HeartModel to BeatModelInterface -----
class HeartAdapter implements BeatModelInterface {
    private final HeartModelInterface heart;
    HeartAdapter(HeartModelInterface heart) { this.heart = heart; }

    public void initialize() { }
    public void on()  { }
    public void off() { }
    public int getBPM() { return heart.getHeartRate(); }          // translated call
    public void setBPM(int bpm) {                                 // heart can't be set
        throw new UnsupportedOperationException("Cannot set heart rate");
    }
}

// ----- A normal BeatModel for comparison -----
class BeatModel implements BeatModelInterface {
    private int bpm = 90;
    public void initialize() { System.out.println("BeatModel initialised"); }
    public void on()  { System.out.println("BeatModel ON"); }
    public void off() { System.out.println("BeatModel OFF"); }
    public void setBPM(int bpm) { this.bpm = bpm; }
    public int getBPM() { return bpm; }
}

// ----- Client: works only with BeatModelInterface -----
class DJView {
    void show(BeatModelInterface model) {
        System.out.println("Current BPM = " + model.getBPM());
        try {
            model.setBPM(120);
            System.out.println("After setBPM(120) -> " + model.getBPM());
        } catch (UnsupportedOperationException e) {
            System.out.println("setBPM not supported: " + e.getMessage());
        }
    }
}

public class Main {
    public static void main(String[] args) {
        DJView view = new DJView();
        System.out.println("== BeatModel ==");
        view.show(new BeatModel());
        System.out.println("== HeartModel via HeartAdapter ==");
        view.show(new HeartAdapter(new HeartModel()));
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
== BeatModel ==
Current BPM = 90
After setBPM(120) -> 120
== HeartModel via HeartAdapter ==
Current BPM = 72
setBPM not supported: Cannot set heart rate
```

**Viva:**
- Which method calls are translated by the adapter? (getBPM -> getHeartRate)
- Why does setBPM throw an exception? (adaptee can't support it)
- Adapter vs Facade?

---

## Q2. Proxy - virtual image loading

**Problem:** Implement Proxy that efficiently manages loading and displaying images by controlling access to the real image object.

**Idea:** `ProxyImage` is a *virtual proxy*: the expensive `RealImage` is created only on the first `display()` and reused after.

**File:** `Main.java`

```java
interface Image { void display(); }

// Real subject: expensive to create (loads from disk in constructor)
class RealImage implements Image {
    private final String fileName;
    RealImage(String fileName) {
        this.fileName = fileName;
        loadFromDisk();
    }
    private void loadFromDisk() { System.out.println("Loading " + fileName + " from disk..."); }
    public void display() { System.out.println("Displaying " + fileName); }
}

// Proxy: creates RealImage only when it is first needed (lazy loading)
class ProxyImage implements Image {
    private final String fileName;
    private RealImage realImage;
    ProxyImage(String fileName) { this.fileName = fileName; }
    public void display() {
        if (realImage == null) realImage = new RealImage(fileName);
        realImage.display();
    }
}

public class Main {
    public static void main(String[] args) {
        Image img1 = new ProxyImage("photo1.jpg");
        Image img2 = new ProxyImage("photo2.jpg");
        System.out.println("Proxies created - nothing loaded yet\n");

        img1.display();      // loads + displays
        img1.display();      // displays only (cached)
        System.out.println();
        img2.display();      // loads + displays
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Proxies created - nothing loaded yet

Loading photo1.jpg from disk...
Displaying photo1.jpg
Displaying photo1.jpg

Loading photo2.jpg from disk...
Displaying photo2.jpg
```

**Viva:**
- Types of proxy? (virtual, remote, protection, caching)
- Proxy vs Decorator?
- Why is the real image not loaded at proxy creation?

---

## Q3. Decorator - Pizza toppings

**Problem:** Create a basic Pizza and add toppings (cheese, olives, mushrooms) as decorators extending a base decorator.

**Idea:** `ToppingDecorator` implements `Pizza` and holds a `Pizza`. Each topping adds to description and cost, and toppings can be stacked in any order or repeated.

**File:** `Main.java`

```java
// ----- Component -----
interface Pizza {
    String getDescription();
    double getCost();
}

// ----- Concrete Component -----
class BasicPizza implements Pizza {
    public String getDescription() { return "Basic Pizza"; }
    public double getCost() { return 150.0; }
}

// ----- Base Decorator -----
abstract class ToppingDecorator implements Pizza {
    protected Pizza pizza;
    ToppingDecorator(Pizza pizza) { this.pizza = pizza; }
}

// ----- Concrete Decorators -----
class Cheese extends ToppingDecorator {
    Cheese(Pizza p) { super(p); }
    public String getDescription() { return pizza.getDescription() + ", Cheese"; }
    public double getCost() { return pizza.getCost() + 40.0; }
}
class Olives extends ToppingDecorator {
    Olives(Pizza p) { super(p); }
    public String getDescription() { return pizza.getDescription() + ", Olives"; }
    public double getCost() { return pizza.getCost() + 30.0; }
}
class Mushroom extends ToppingDecorator {
    Mushroom(Pizza p) { super(p); }
    public String getDescription() { return pizza.getDescription() + ", Mushroom"; }
    public double getCost() { return pizza.getCost() + 35.0; }
}

public class Main {
    public static void main(String[] args) {
        Pizza p1 = new BasicPizza();
        System.out.println(p1.getDescription() + " = Rs." + p1.getCost());

        Pizza p2 = new Mushroom(new Olives(new Cheese(new BasicPizza())));
        System.out.println(p2.getDescription() + " = Rs." + p2.getCost());

        Pizza p3 = new Cheese(new Cheese(new BasicPizza()));   // double cheese!
        System.out.println(p3.getDescription() + " = Rs." + p3.getCost());
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Basic Pizza = Rs.150.0
Basic Pizza, Cheese, Olives, Mushroom = Rs.255.0
Basic Pizza, Cheese, Cheese = Rs.230.0
```

**Viva:**
- Why decorators instead of subclasses like `CheeseOlivePizza`? (class explosion)
- How is the total cost calculated? (recursive delegation)
- What SOLID principle is shown? (Open/Closed)

---
