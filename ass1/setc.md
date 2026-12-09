# Assignment 1: SOLID Principles and MVC - Set C

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Q1 of Set A (MVC) is a web project with its own setup further down. All other programs here are single-file.
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Liskov Substitution Principle - Bird / Penguin

**Problem:** Bird has fly(); Penguin extends Bird but cannot fly, so fly() throws or does nothing. Refactor so Penguin does not inherit a fly() it cannot honour.

**Idea:** `Bird` has only what every bird does (`eat`). Birds that really fly extend `FlyingBird` (`fly()`). `Penguin` extends `Bird` only. Now every `Bird` is substitutable, and code taking a `FlyingBird` can safely call `fly()`.

**File:** `Main.java`

```java
import java.util.*;

// Base class: only what EVERY bird can do
abstract class Bird {
    protected final String name;
    Bird(String name) { this.name = name; }
    void eat() { System.out.println(name + " is eating"); }
}

// Only birds that really fly promise fly()
interface Flyable { void fly(); }
abstract class FlyingBird extends Bird implements Flyable {
    FlyingBird(String name) { super(name); }
    public abstract void fly();
}

class Sparrow extends FlyingBird {
    Sparrow() { super("Sparrow"); }
    public void fly() { System.out.println("Sparrow is flying high"); }
}

class Eagle extends FlyingBird {
    Eagle() { super("Eagle"); }
    public void fly() { System.out.println("Eagle is soaring"); }
}

// Penguin is a Bird but NOT a FlyingBird -> no broken fly()
class Penguin extends Bird {
    Penguin() { super("Penguin"); }
    void swim() { System.out.println("Penguin is swimming"); }
}

public class Main {
    static void makeItFly(FlyingBird b) { b.fly(); }          // safe for every FlyingBird

    public static void main(String[] args) {
        List<Bird> all = Arrays.asList(new Sparrow(), new Eagle(), new Penguin());
        for (Bird b : all) b.eat();                           // every Bird substitutable

        System.out.println();
        List<FlyingBird> flyers = Arrays.asList(new Sparrow(), new Eagle());
        for (FlyingBird b : flyers) makeItFly(b);

        new Penguin().swim();
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Sparrow is eating
Eagle is eating
Penguin is eating

Sparrow is flying high
Eagle is soaring
Penguin is swimming
```

**Viva:**
- State LSP. (objects of a subclass must be usable wherever the base class is expected, without breaking the program)
- How did the old design break it? (Penguin.fly() throws -> caller's expectation fails)
- Classic LSP example besides Bird? (Square extends Rectangle)
- How do you recognise an LSP violation? (empty overrides, UnsupportedOperationException, instanceof checks)

---

## Q2. Full SOLID refactoring - OrderProcessor

**Problem:** A monolithic OrderProcessor validates, calculates price (tax/discount), saves, e-mails and logs, with if(order.type == ...) chains. Refactor using all five SOLID principles.

**Idea:** **S**: split into `BasicOrderValidator`, price calculators, `InMemoryOrderRepository`, `EmailNotifier`, `ConsoleLogger`. **O**: new order type = new `...OrderProcessor` + one `register(...)` line (no edit to existing code). **L**: `Digital/PhysicalOrderProcessor` are drop-in replacements for `OrderProcessor` (only override the `postProcess` hook). **I**: five tiny interfaces. **D**: `OrderProcessor` receives interfaces through its constructor - it never calls `new` on a concrete collaborator.

**File:** `Main.java`

```java
import java.util.*;
import java.util.function.Supplier;

// ---------- Domain ----------
enum OrderType { DIGITAL, PHYSICAL }

class Order {
    final int id;
    final String customerEmail;
    final OrderType type;
    final double amount;
    final double discountPercent;
    double total;
    Order(int id, String email, OrderType type, double amount, double discountPercent) {
        this.id = id; this.customerEmail = email; this.type = type;
        this.amount = amount; this.discountPercent = discountPercent;
    }
}

// ---------- ISP: small, focused interfaces ----------
interface OrderValidator   { boolean isValid(Order o); }
interface PriceCalculator  { double calculateTotal(Order o); }
interface OrderRepository  { void save(Order o); }
interface Notifier         { void notifyCustomer(Order o); }
interface ActivityLogger   { void log(String message); }

// ---------- SRP: one class = one job ----------
class BasicOrderValidator implements OrderValidator {
    public boolean isValid(Order o) {
        return o.amount > 0 && o.customerEmail != null && o.customerEmail.contains("@");
    }
}
class DigitalPriceCalculator implements PriceCalculator {          // tax only
    public double calculateTotal(Order o) {
        double afterDiscount = o.amount * (1 - o.discountPercent / 100);
        return afterDiscount * 1.18;
    }
}
class PhysicalPriceCalculator implements PriceCalculator {         // tax + shipping
    public double calculateTotal(Order o) {
        double afterDiscount = o.amount * (1 - o.discountPercent / 100);
        return afterDiscount * 1.18 + 50;
    }
}
class InMemoryOrderRepository implements OrderRepository {
    private final List<Order> db = new ArrayList<>();
    public void save(Order o) { db.add(o); }
    int count() { return db.size(); }
}
class EmailNotifier implements Notifier {
    public void notifyCustomer(Order o) {
        System.out.println("   [Email] to " + o.customerEmail + ": order #" + o.id + " confirmed, total Rs." + String.format("%.2f", o.total));
    }
}
class ConsoleLogger implements ActivityLogger {
    public void log(String m) { System.out.println("   [LOG] " + m); }
}

// ---------- DIP: depends only on abstractions (injected) ----------
class OrderProcessor {
    private final OrderValidator validator;
    private final PriceCalculator calculator;
    private final OrderRepository repository;
    private final Notifier notifier;
    private final ActivityLogger logger;

    OrderProcessor(OrderValidator v, PriceCalculator c, OrderRepository r, Notifier n, ActivityLogger l) {
        validator = v; calculator = c; repository = r; notifier = n; logger = l;
    }

    // same contract for every subclass (LSP)
    public final boolean process(Order o) {
        logger.log("Processing order #" + o.id + " (" + o.type + ")");
        if (!validator.isValid(o)) { logger.log("Order #" + o.id + " INVALID"); return false; }
        o.total = calculator.calculateTotal(o);
        repository.save(o);
        notifier.notifyCustomer(o);
        postProcess(o);                       // extension hook
        logger.log("Order #" + o.id + " done");
        return true;
    }
    protected void postProcess(Order o) { }   // default: nothing extra
}

// ---------- OCP + LSP: new order types = new subclasses, no edits above ----------
class DigitalOrderProcessor extends OrderProcessor {
    DigitalOrderProcessor(OrderValidator v, OrderRepository r, Notifier n, ActivityLogger l) {
        super(v, new DigitalPriceCalculator(), r, n, l);
    }
    @Override protected void postProcess(Order o) { System.out.println("   [Digital] download link e-mailed"); }
}
class PhysicalOrderProcessor extends OrderProcessor {
    PhysicalOrderProcessor(OrderValidator v, OrderRepository r, Notifier n, ActivityLogger l) {
        super(v, new PhysicalPriceCalculator(), r, n, l);
    }
    @Override protected void postProcess(Order o) { System.out.println("   [Physical] shipping label created"); }
}

// Factory/registry: replaces the big if(order.type == ...) chain
class OrderProcessorFactory {
    private final Map<OrderType, Supplier<OrderProcessor>> registry = new EnumMap<>(OrderType.class);
    void register(OrderType t, Supplier<OrderProcessor> s) { registry.put(t, s); }
    OrderProcessor create(OrderType t) { return registry.get(t).get(); }
}

public class Main {
    public static void main(String[] args) {
        OrderValidator validator = new BasicOrderValidator();
        InMemoryOrderRepository repo = new InMemoryOrderRepository();
        Notifier notifier = new EmailNotifier();
        ActivityLogger logger = new ConsoleLogger();

        OrderProcessorFactory factory = new OrderProcessorFactory();
        factory.register(OrderType.DIGITAL,  () -> new DigitalOrderProcessor(validator, repo, notifier, logger));
        factory.register(OrderType.PHYSICAL, () -> new PhysicalOrderProcessor(validator, repo, notifier, logger));

        Order[] orders = {
            new Order(1, "amit@mail.com", OrderType.DIGITAL, 1000, 10),
            new Order(2, "sneha@mail.com", OrderType.PHYSICAL, 2000, 0),
            new Order(3, "bad-email", OrderType.PHYSICAL, 500, 0)
        };
        for (Order o : orders) {
            OrderProcessor p = factory.create(o.type);    // any subclass substitutes OrderProcessor
            p.process(o);
            System.out.println();
        }
        System.out.println("Orders saved: " + repo.count());
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
   [LOG] Processing order #1 (DIGITAL)
   [Email] to amit@mail.com: order #1 confirmed, total Rs.1062.00
   [Digital] download link e-mailed
   [LOG] Order #1 done

   [LOG] Processing order #2 (PHYSICAL)
   [Email] to sneha@mail.com: order #2 confirmed, total Rs.2410.00
   [Physical] shipping label created
   [LOG] Order #2 done

   [LOG] Processing order #3 (PHYSICAL)
   [LOG] Order #3 INVALID

Orders saved: 2
```

**Viva:**
- Map each SOLID letter to a line of this code.
- Where did the `if (type == ...)` chain go? (factory/registry + polymorphism)
- What is Dependency Injection here? (constructor injection of interfaces) How does it help testing? (pass fakes/mocks)
- How would you add a GIFT_CARD order type? (new class + register in factory; no existing class edited)
- Why is `process()` declared `final`? (keeps the contract identical for all subclasses - LSP)

---
