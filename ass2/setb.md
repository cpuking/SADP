# Assignment 2: Creational Design Patterns - Set B

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Abstract Factory - Cars (North America / Europe)

**Problem:** Implement Abstract Factory to create cars and specifications specific to North America and Europe.

**Idea:** `CarFactory` builds a `Car` and its `CarSpecification` together, so a region's car always gets that region's spec.

**File:** `Main.java`

```java
// ----- Abstract Products -----
interface Car { void assemble(); }
interface CarSpecification { void display(); }

// ----- North America products -----
class NorthAmericaCar implements Car {
    public void assemble() { System.out.println("Assembling a Ford F-150 (North America plant)"); }
}
class NorthAmericaSpecification implements CarSpecification {
    public void display() {
        System.out.println("Spec: Left-hand drive | Speed in mph | EPA emission norms | Fuel: gallons");
    }
}

// ----- Europe products -----
class EuropeCar implements Car {
    public void assemble() { System.out.println("Assembling a Volkswagen Golf (Europe plant)"); }
}
class EuropeSpecification implements CarSpecification {
    public void display() {
        System.out.println("Spec: Left-hand drive (right-hand in UK) | Speed in km/h | Euro 6 emission norms | Fuel: litres");
    }
}

// ----- Abstract Factory -----
interface CarFactory {
    Car buildCar();
    CarSpecification buildSpecification();
}
class NorthAmericaCarFactory implements CarFactory {
    public Car buildCar() { return new NorthAmericaCar(); }
    public CarSpecification buildSpecification() { return new NorthAmericaSpecification(); }
}
class EuropeCarFactory implements CarFactory {
    public Car buildCar() { return new EuropeCar(); }
    public CarSpecification buildSpecification() { return new EuropeSpecification(); }
}

public class Main {
    static void order(CarFactory factory) {
        Car car = factory.buildCar();
        CarSpecification spec = factory.buildSpecification();
        car.assemble();
        spec.display();
    }
    public static void main(String[] args) {
        System.out.println("== North America ==");
        order(new NorthAmericaCarFactory());
        System.out.println("\n== Europe ==");
        order(new EuropeCarFactory());
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
== North America ==
Assembling a Ford F-150 (North America plant)
Spec: Left-hand drive | Speed in mph | EPA emission norms | Fuel: gallons

== Europe ==
Assembling a Volkswagen Golf (Europe plant)
Spec: Left-hand drive (right-hand in UK) | Speed in km/h | Euro 6 emission norms | Fuel: litres
```

**Viva:**
- Why is Abstract Factory better than creating cars with `new`?
- What guarantees that a NA car never gets a European spec? (one factory creates the whole family)
- What changes if a new region (Asia) is added?

---

## Q2. Singleton with multithreading

**Problem:** Implement Singleton pattern for multithreading.

**Idea:** Six threads call `getInstance()` at the same time; double-checked locking makes sure only one object is created. The counter is `synchronized` so increments are safe.

**File:** `Main.java`

```java
class Singleton {
    private static volatile Singleton instance;
    private int counter = 0;

    private Singleton() {
        System.out.println(">>> Singleton object created by " + Thread.currentThread().getName());
    }

    public static Singleton getInstance() {
        if (instance == null) {
            synchronized (Singleton.class) {
                if (instance == null) {
                    instance = new Singleton();
                }
            }
        }
        return instance;
    }

    public synchronized int increment() { return ++counter; }
}

class Worker extends Thread {
    Worker(String name) { super(name); }
    public void run() {
        Singleton s = Singleton.getInstance();
        int v = s.increment();
        System.out.println(getName() + " -> instance " + System.identityHashCode(s) + ", counter = " + v);
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        Worker[] w = new Worker[6];
        for (int i = 0; i < w.length; i++) { w[i] = new Worker("T" + (i + 1)); w[i].start(); }
        for (Worker t : w) t.join();
        System.out.println("Final counter = " + Singleton.getInstance().increment() + " (6 threads + this call = 7)");
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
>>> Singleton object created by T4
T3 -> instance 1277322943, counter = 4
T5 -> instance 1277322943, counter = 5
T2 -> instance 1277322943, counter = 1
T1 -> instance 1277322943, counter = 6
T6 -> instance 1277322943, counter = 3
T4 -> instance 1277322943, counter = 2
Final counter = 7 (6 threads + this call = 7)
```

> Note: Thread order will vary run to run. The line `Singleton object created by ...` must appear **only once**.

**Viva:**
- What happens if two threads call getInstance() at once in a non-synchronized singleton? (two objects)
- Why a second null check inside synchronized?
- Lazy vs eager initialisation?

---
