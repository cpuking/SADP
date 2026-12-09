# Assignment 4: Behavioral Design Patterns - Set C

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Iterator - Breakfast / Lunch / Dinner menu

**Problem:** Implement the Iterator pattern for designing a Breakfast, Lunch or Dinner menu.

**Idea:** Three menus store items differently (ArrayList, array, Map) but each returns an `Iterator<MenuItem>`. `Waitress` prints all of them with one loop and never learns the internal structure.

**File:** `Main.java`

```java
import java.util.*;

class MenuItem {
    private final String name, description;
    private final boolean vegetarian;
    private final double price;
    MenuItem(String name, String description, boolean vegetarian, double price) {
        this.name = name; this.description = description; this.vegetarian = vegetarian; this.price = price;
    }
    String getName() { return name; }
    String getDescription() { return description; }
    double getPrice() { return price; }
    boolean isVegetarian() { return vegetarian; }
    public String toString() { return name + (vegetarian ? " (v)" : "") + ", Rs." + price + " -- " + description; }
}

// Aggregate interface: every menu can give us an Iterator
interface Menu { Iterator<MenuItem> createIterator(); }

// ----- Breakfast menu: backed by an ArrayList -----
class BreakfastMenu implements Menu {
    private final ArrayList<MenuItem> items = new ArrayList<>();
    BreakfastMenu() {
        items.add(new MenuItem("Pancakes", "Pancakes with maple syrup", true, 80));
        items.add(new MenuItem("Egg Sandwich", "Fried egg with toast", false, 70));
    }
    public Iterator<MenuItem> createIterator() { return items.iterator(); }   // built-in iterator
}

// ----- Lunch menu: backed by an ARRAY (needs our own iterator) -----
class LunchMenu implements Menu {
    private final MenuItem[] items = new MenuItem[4];
    private int count = 0;
    LunchMenu() {
        add("Veg Thali", "Roti, dal, rice, sabzi", true, 150);
        add("Chicken Biryani", "Hyderabadi style biryani", false, 220);
    }
    private void add(String n, String d, boolean v, double p) { items[count++] = new MenuItem(n, d, v, p); }

    public Iterator<MenuItem> createIterator() { return new LunchMenuIterator(items, count); }

    private static class LunchMenuIterator implements Iterator<MenuItem> {
        private final MenuItem[] items; private final int size; private int position = 0;
        LunchMenuIterator(MenuItem[] items, int size) { this.items = items; this.size = size; }
        public boolean hasNext() { return position < size; }
        public MenuItem next() { return items[position++]; }
    }
}

// ----- Dinner menu: backed by a HashMap -----
class DinnerMenu implements Menu {
    private final Map<String, MenuItem> items = new LinkedHashMap<>();
    DinnerMenu() {
        MenuItem a = new MenuItem("Paneer Butter Masala", "Paneer in creamy tomato gravy", true, 200);
        MenuItem b = new MenuItem("Grilled Fish", "Fish with lemon butter", false, 280);
        items.put(a.getName(), a);
        items.put(b.getName(), b);
    }
    public Iterator<MenuItem> createIterator() { return items.values().iterator(); }
}

// ----- Client: doesn't care how each menu stores its items -----
class Waitress {
    private final Map<String, Menu> menus;
    Waitress(Map<String, Menu> menus) { this.menus = menus; }
    void printMenu() {
        for (Map.Entry<String, Menu> e : menus.entrySet()) {
            System.out.println("\n--- " + e.getKey() + " ---");
            printMenu(e.getValue().createIterator());
        }
    }
    private void printMenu(Iterator<MenuItem> it) {
        while (it.hasNext()) System.out.println(it.next());
    }
}

public class Main {
    public static void main(String[] args) {
        Map<String, Menu> menus = new LinkedHashMap<>();
        menus.put("BREAKFAST", new BreakfastMenu());
        menus.put("LUNCH", new LunchMenu());
        menus.put("DINNER", new DinnerMenu());
        new Waitress(menus).printMenu();
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text

--- BREAKFAST ---
Pancakes (v), Rs.80.0 -- Pancakes with maple syrup
Egg Sandwich, Rs.70.0 -- Fried egg with toast

--- LUNCH ---
Veg Thali (v), Rs.150.0 -- Roti, dal, rice, sabzi
Chicken Biryani, Rs.220.0 -- Hyderabadi style biryani

--- DINNER ---
Paneer Butter Masala (v), Rs.200.0 -- Paneer in creamy tomato gravy
Grilled Fish, Rs.280.0 -- Fish with lemon butter
```

**Viva:**
- What does Iterator expose? (hasNext, next) and what does it hide? (the collection's structure)
- Why does the Waitress work for all menus?
- Internal vs external iterator?

---
