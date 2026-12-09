# Assignment 3: Structural Design Patterns - Set A

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Decorator - I/O (uppercase to lowercase)

**Problem:** Implement an I/O Decorator that converts uppercase letters to lowercase.

**Idea:** `LowerCaseInputStream extends FilterInputStream` wraps any `InputStream` and lower-cases every byte it reads. Decorators can be stacked (`Buffered` -> `LowerCase`).

**File:** `Main.java`

```java
import java.io.*;

// Decorator: wraps any InputStream and converts uppercase letters to lowercase
class LowerCaseInputStream extends FilterInputStream {
    public LowerCaseInputStream(InputStream in) { super(in); }

    @Override
    public int read() throws IOException {
        int c = super.read();
        return (c == -1) ? c : Character.toLowerCase((char) c);
    }

    @Override
    public int read(byte[] b, int offset, int len) throws IOException {
        int result = super.read(b, offset, len);
        for (int i = offset; i < offset + result; i++) {
            b[i] = (byte) Character.toLowerCase((char) b[i]);
        }
        return result;
    }
}

public class Main {
    public static void main(String[] args) throws IOException {
        String text = "I KNOW the Decorator Pattern THEREFORE I RULE!";
        int c;
        // Decorators stacked: ByteArrayInputStream -> BufferedInputStream -> LowerCaseInputStream
        try (InputStream in = new LowerCaseInputStream(
                new BufferedInputStream(
                    new ByteArrayInputStream(text.getBytes())))) {
            while ((c = in.read()) >= 0) {
                System.out.print((char) c);
            }
        }
        System.out.println();
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
i know the decorator pattern therefore i rule!
```

**Viva:**
- Which Java classes use Decorator? (BufferedInputStream, DataInputStream, FilterInputStream)
- Decorator vs inheritance? (runtime vs compile-time extension)
- Why does the decorator extend the same abstract type as the object it wraps?

---

## Q2. Adapter - Enumeration to Iterator

**Problem:** Implement the Adapter pattern for Enumeration -> Iterator.

**Idea:** `EnumerationIterator` implements the new `Iterator` interface but delegates to an old `Enumeration`. `remove()` is unsupported because Enumeration is read-only.

**File:** `Main.java`

```java
import java.util.*;

// Adapter: makes an old Enumeration look like the new Iterator
class EnumerationIterator<T> implements Iterator<T> {
    private final Enumeration<T> enumeration;

    EnumerationIterator(Enumeration<T> enumeration) { this.enumeration = enumeration; }

    public boolean hasNext() { return enumeration.hasMoreElements(); }
    public T next()          { return enumeration.nextElement(); }
    public void remove()     { throw new UnsupportedOperationException("Enumeration is read-only"); }
}

public class Main {
    public static void main(String[] args) {
        Vector<String> v = new Vector<>(Arrays.asList("Pune", "Mumbai", "Nashik", "Nagpur"));

        Enumeration<String> en = v.elements();            // old-style interface
        Iterator<String> it = new EnumerationIterator<>(en);   // adapted to Iterator

        while (it.hasNext()) {
            System.out.println(it.next());
        }

        try {
            it.remove();
        } catch (UnsupportedOperationException e) {
            System.out.println("remove() -> " + e.getMessage());
        }
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Pune
Mumbai
Nashik
Nagpur
remove() -> Enumeration is read-only
```

**Viva:**
- What problem does Adapter solve? (incompatible interfaces)
- Object adapter vs class adapter? (composition vs inheritance)
- Which is the Target, Adaptee, Adapter here?

---

## Q3. Bridge - producing and assembling two vehicles

**Problem:** Implement Bridge to produce and assemble two different vehicles.

**Idea:** Abstraction = `Vehicle` (`Car`, `Bike`); Implementor = `Workshop` (`Produce`, `Assemble`). Both hierarchies vary independently, joined by a reference (the bridge).

**File:** `Main.java`

```java
// ----- Implementor hierarchy -----
interface Workshop { void work(String vehicle); }

class Produce implements Workshop {
    public void work(String vehicle) { System.out.println("Producing parts of " + vehicle); }
}
class Assemble implements Workshop {
    public void work(String vehicle) { System.out.println("Assembling " + vehicle); }
}

// ----- Abstraction hierarchy -----
abstract class Vehicle {
    protected Workshop workshop1, workshop2;
    protected Vehicle(Workshop w1, Workshop w2) { workshop1 = w1; workshop2 = w2; }
    abstract void manufacture();
}

class Car extends Vehicle {
    Car(Workshop w1, Workshop w2) { super(w1, w2); }
    void manufacture() {
        workshop1.work("Car");
        workshop2.work("Car");
    }
}

class Bike extends Vehicle {
    Bike(Workshop w1, Workshop w2) { super(w1, w2); }
    void manufacture() {
        workshop1.work("Bike");
        workshop2.work("Bike");
    }
}

public class Main {
    public static void main(String[] args) {
        Vehicle car  = new Car(new Produce(), new Assemble());
        Vehicle bike = new Bike(new Produce(), new Assemble());
        car.manufacture();
        bike.manufacture();
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Producing parts of Car
Assembling Car
Producing parts of Bike
Assembling Bike
```

**Viva:**
- What does Bridge decouple? (abstraction from implementation)
- Bridge vs Adapter?
- How would you add a `Paint` workshop? (new class, nothing else changes)

---
