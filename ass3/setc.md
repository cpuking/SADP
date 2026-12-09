# Assignment 3: Structural Design Patterns - Set C

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Composite - Employee / Manager hierarchy

**Problem:** Employees can be individual workers or managers supervising a team. Use Composite to treat both uniformly.

**Idea:** `Employee` is the component, `Developer` is the leaf, `Manager` is the composite holding a list of `Employee`. `showDetails()` and `getSalary()` work the same on both, recursively.

**File:** `Main.java`

```java
import java.util.*;

// ----- Component -----
interface Employee {
    void showDetails(String indent);
    double getSalary();           // for a manager: own salary + whole team
}

// ----- Leaf -----
class Developer implements Employee {
    private final String name;
    private final double salary;
    Developer(String name, double salary) { this.name = name; this.salary = salary; }
    public void showDetails(String indent) { System.out.println(indent + "Developer: " + name + " (Rs." + salary + ")"); }
    public double getSalary() { return salary; }
}

// ----- Composite -----
class Manager implements Employee {
    private final String name;
    private final double salary;
    private final List<Employee> team = new ArrayList<>();
    Manager(String name, double salary) { this.name = name; this.salary = salary; }
    void add(Employee e)    { team.add(e); }
    void remove(Employee e) { team.remove(e); }
    public void showDetails(String indent) {
        System.out.println(indent + "Manager: " + name + " (Rs." + salary + ")");
        for (Employee e : team) e.showDetails(indent + "    ");   // same call on leaf or composite
    }
    public double getSalary() {
        double total = salary;
        for (Employee e : team) total += e.getSalary();
        return total;
    }
}

public class Main {
    public static void main(String[] args) {
        Employee dev1 = new Developer("Amit", 50000);
        Employee dev2 = new Developer("Sneha", 55000);
        Employee dev3 = new Developer("Rahul", 48000);

        Manager teamLead = new Manager("Priya", 90000);
        teamLead.add(dev1);
        teamLead.add(dev2);

        Manager ceo = new Manager("Vikram", 200000);
        ceo.add(teamLead);
        ceo.add(dev3);

        ceo.showDetails("");                      // treated uniformly
        System.out.println("Total salary cost under CEO: Rs." + ceo.getSalary());
        System.out.println("Total salary cost under Priya: Rs." + teamLead.getSalary());
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Manager: Vikram (Rs.200000.0)
    Manager: Priya (Rs.90000.0)
        Developer: Amit (Rs.50000.0)
        Developer: Sneha (Rs.55000.0)
    Developer: Rahul (Rs.48000.0)
Total salary cost under CEO: Rs.443000.0
Total salary cost under Priya: Rs.195000.0
```

**Viva:**
- Which classes are Component, Leaf, Composite?
- Where else is Composite used? (file system, GUI containers, menus)
- Why does Manager implement the same interface as Developer?

---
