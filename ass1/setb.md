# Assignment 1: SOLID Principles and MVC - Set B

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Q1 of Set A (MVC) is a web project with its own setup further down. All other programs here are single-file.
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Single Responsibility Principle - Student

**Problem:** A Student class stores name and marks, calculates the average and saves to a file. Refactor so each class has one responsibility.

**Idea:** `Student` = data only. `GradeCalculator` = average + grade. `StudentRepository` = saving to file. A change in grading rules or storage format now touches only one class.

**File:** `Main.java`

```java
import java.io.*;
import java.util.*;

// 1) Student: ONLY holds student data
class Student {
    private final String name;
    private final List<Integer> marks;
    Student(String name, List<Integer> marks) { this.name = name; this.marks = marks; }
    String getName() { return name; }
    List<Integer> getMarks() { return marks; }
}

// 2) GradeCalculator: ONLY calculates average and grade
class GradeCalculator {
    double calculateAverage(List<Integer> marks) {
        if (marks.isEmpty()) return 0;
        int sum = 0;
        for (int m : marks) sum += m;
        return (double) sum / marks.size();
    }
    String findGrade(double average) {
        if (average >= 75) return "A";
        if (average >= 60) return "B";
        if (average >= 40) return "C";
        return "F";
    }
}

// 3) StudentRepository: ONLY saves data
class StudentRepository {
    private final String fileName;
    StudentRepository(String fileName) { this.fileName = fileName; }

    void save(Student s, double average, String grade) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName, true))) {
            out.println(s.getName() + "," + s.getMarks() + "," + average + "," + grade);
        }
    }
}

public class Main {
    public static void main(String[] args) throws IOException {
        Student s = new Student("Rohan", Arrays.asList(78, 85, 69, 90));

        GradeCalculator calc = new GradeCalculator();
        double avg = calc.calculateAverage(s.getMarks());
        String grade = calc.findGrade(avg);
        System.out.println(s.getName() + " -> average = " + avg + ", grade = " + grade);

        new StudentRepository("students.txt").save(s, avg, grade);
        System.out.println("Saved to students.txt");
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Rohan -> average = 80.5, grade = A
Saved to students.txt
```

> Note: The program appends a line to `students.txt` in the current folder.

**Viva:**
- State SRP. (a class should have only one reason to change)
- Name the three reasons-to-change in the original class. (data, calculation rules, storage)
- What is the benefit? (easier testing, smaller classes, fewer bugs when changing)
- Is a class with 10 methods automatically violating SRP? (No - what matters is one responsibility, not method count)

---

## Q2. Interface Segregation Principle - Worker

**Problem:** One big Worker interface has work(), eat(), sleep(), get_paid(). RobotWorker cannot eat or sleep. Split it into smaller interfaces.

**Idea:** `Workable`, `Feedable`, `Restable`, `Payable`. `HumanWorker` implements all four; `RobotWorker` only `Workable` and `Payable`, so it is never forced to write empty/exception methods.

**File:** `Main.java`

```java
// Small, specific interfaces
interface Workable { void work(); }
interface Feedable { void eat(); }
interface Restable { void sleep(); }
interface Payable  { void getPaid(); }

class HumanWorker implements Workable, Feedable, Restable, Payable {
    public void work()    { System.out.println("Human is working"); }
    public void eat()     { System.out.println("Human is eating lunch"); }
    public void sleep()   { System.out.println("Human is sleeping"); }
    public void getPaid() { System.out.println("Human receives salary"); }
}

// Robot is NOT forced to implement eat() or sleep()
class RobotWorker implements Workable, Payable {
    public void work()    { System.out.println("Robot is working 24x7"); }
    public void getPaid() { System.out.println("Robot's maintenance budget is paid"); }
}

public class Main {
    public static void main(String[] args) {
        HumanWorker human = new HumanWorker();
        RobotWorker robot = new RobotWorker();

        Workable[] workers = { human, robot };
        for (Workable w : workers) w.work();

        Feedable f = human;  f.eat();
        Restable r = human;  r.sleep();

        Payable[] payroll = { human, robot };
        for (Payable p : payroll) p.getPaid();
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Human is working
Robot is working 24x7
Human is eating lunch
Human is sleeping
Human receives salary
Robot's maintenance budget is paid
```

**Viva:**
- State ISP. (clients should not be forced to depend on methods they don't use)
- What was wrong with the single Worker interface? (Robot had to implement eat()/sleep())
- ISP vs SRP? (ISP is about interfaces seen by clients, SRP about classes)
- Can one class implement many interfaces in Java? (yes)

---
