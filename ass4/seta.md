# Assignment 4: Behavioral Design Patterns - Set A

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Observer - Weather Station (java.util.Observable)

**Problem:** Weather station using built-in `java.util.Observable` with temperature, humidity, pressure and methods measurementsChanged(), setMeasurements(), getTemperature(), getHumidity(), getPressure().

**Idea:** `WeatherData extends Observable` (subject). `setChanged()` + `notifyObservers()` push a notification; each display (`Observer`) *pulls* data using the getters.

**File:** `Main.java`

```java
import java.util.Observable;
import java.util.Observer;

// ----- Subject: uses built-in java.util.Observable -----
class WeatherData extends Observable {
    private float temperature, humidity, pressure;

    public void measurementsChanged() {
        setChanged();            // mark state as changed
        notifyObservers();       // PULL style: observers call the getters
    }
    public void setMeasurements(float temperature, float humidity, float pressure) {
        this.temperature = temperature;
        this.humidity = humidity;
        this.pressure = pressure;
        measurementsChanged();
    }
    public float getTemperature() { return temperature; }
    public float getHumidity()    { return humidity; }
    public float getPressure()    { return pressure; }
}

// ----- Observers -----
class CurrentConditionsDisplay implements Observer {
    Observable observable;
    private float temperature, humidity;
    CurrentConditionsDisplay(Observable observable) {
        this.observable = observable;
        observable.addObserver(this);
    }
    public void update(Observable obs, Object arg) {
        if (obs instanceof WeatherData) {
            WeatherData w = (WeatherData) obs;
            temperature = w.getTemperature();
            humidity = w.getHumidity();
            display();
        }
    }
    void display() { System.out.println("Current conditions: " + temperature + "C degrees and " + humidity + "% humidity"); }
}

class StatisticsDisplay implements Observer {
    private float maxTemp = Float.MIN_VALUE, minTemp = Float.MAX_VALUE, tempSum = 0;
    private int count = 0;
    StatisticsDisplay(Observable observable) { observable.addObserver(this); }
    public void update(Observable obs, Object arg) {
        if (obs instanceof WeatherData) {
            float t = ((WeatherData) obs).getTemperature();
            tempSum += t; count++;
            if (t > maxTemp) maxTemp = t;
            if (t < minTemp) minTemp = t;
            System.out.println("Avg/Max/Min temperature = " + (tempSum / count) + "/" + maxTemp + "/" + minTemp);
        }
    }
}

class PressureDisplay implements Observer {
    PressureDisplay(Observable observable) { observable.addObserver(this); }
    public void update(Observable obs, Object arg) {
        if (obs instanceof WeatherData)
            System.out.println("Pressure = " + ((WeatherData) obs).getPressure() + " hPa");
    }
}

public class Main {
    public static void main(String[] args) {
        WeatherData weatherData = new WeatherData();
        new CurrentConditionsDisplay(weatherData);
        new StatisticsDisplay(weatherData);
        new PressureDisplay(weatherData);

        weatherData.setMeasurements(27, 65, 1013);
        System.out.println();
        weatherData.setMeasurements(30, 70, 1009);
        System.out.println();
        weatherData.setMeasurements(25, 90, 1005);
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Pressure = 1013.0 hPa
Avg/Max/Min temperature = 27.0/27.0/27.0
Current conditions: 27.0C degrees and 65.0% humidity

Pressure = 1009.0 hPa
Avg/Max/Min temperature = 28.5/30.0/27.0
Current conditions: 30.0C degrees and 70.0% humidity

Pressure = 1005.0 hPa
Avg/Max/Min temperature = 27.333334/30.0/25.0
Current conditions: 25.0C degrees and 90.0% humidity
```

> Note: Compiler prints `Note: Main.java uses or overrides a deprecated API` - that is normal, ignore it (Observable is deprecated but still works). Observers are notified in reverse order of registration.

**Viva:**
- Why is `setChanged()` needed before `notifyObservers()`?
- Push vs pull model of observer?
- Why is Observable deprecated since Java 9? (class, not interface; not thread-safe)

---

## Q2. Command with Undo - Ceiling Fan

**Problem:** Implement an undo command to test a Ceiling fan.

**Idea:** Each command saves the fan's **previous speed** in `execute()`; `undo()` restores it. The remote remembers the last command executed.

**File:** `Main.java`

```java
// ----- Command interface with undo -----
interface Command {
    void execute();
    void undo();
}

// ----- Receiver -----
class CeilingFan {
    static final int HIGH = 3, MEDIUM = 2, LOW = 1, OFF = 0;
    private final String location;
    private int speed = OFF;
    CeilingFan(String location) { this.location = location; }
    void high()   { speed = HIGH;   System.out.println(location + " ceiling fan is on high"); }
    void medium() { speed = MEDIUM; System.out.println(location + " ceiling fan is on medium"); }
    void low()    { speed = LOW;    System.out.println(location + " ceiling fan is on low"); }
    void off()    { speed = OFF;    System.out.println(location + " ceiling fan is off"); }
    int getSpeed() { return speed; }
}

// ----- Concrete commands (each remembers previous speed for undo) -----
abstract class FanSpeedCommand implements Command {
    protected CeilingFan fan;
    protected int prevSpeed;
    FanSpeedCommand(CeilingFan fan) { this.fan = fan; }
    public void undo() {
        switch (prevSpeed) {
            case CeilingFan.HIGH:   fan.high(); break;
            case CeilingFan.MEDIUM: fan.medium(); break;
            case CeilingFan.LOW:    fan.low(); break;
            default:                fan.off();
        }
    }
}
class CeilingFanHighCommand extends FanSpeedCommand {
    CeilingFanHighCommand(CeilingFan f) { super(f); }
    public void execute() { prevSpeed = fan.getSpeed(); fan.high(); }
}
class CeilingFanMediumCommand extends FanSpeedCommand {
    CeilingFanMediumCommand(CeilingFan f) { super(f); }
    public void execute() { prevSpeed = fan.getSpeed(); fan.medium(); }
}
class CeilingFanLowCommand extends FanSpeedCommand {
    CeilingFanLowCommand(CeilingFan f) { super(f); }
    public void execute() { prevSpeed = fan.getSpeed(); fan.low(); }
}
class CeilingFanOffCommand extends FanSpeedCommand {
    CeilingFanOffCommand(CeilingFan f) { super(f); }
    public void execute() { prevSpeed = fan.getSpeed(); fan.off(); }
}

// ----- Invoker -----
class RemoteControlWithUndo {
    private final Command[] onCommands = new Command[7];
    private final Command[] offCommands = new Command[7];
    private Command undoCommand;

    RemoteControlWithUndo() {
        Command none = new Command() {
            public void execute() { }
            public void undo() { }
        };
        for (int i = 0; i < 7; i++) { onCommands[i] = none; offCommands[i] = none; }
        undoCommand = none;
    }
    void setCommand(int slot, Command on, Command off) { onCommands[slot] = on; offCommands[slot] = off; }
    void onButtonWasPushed(int slot)  { onCommands[slot].execute();  undoCommand = onCommands[slot]; }
    void offButtonWasPushed(int slot) { offCommands[slot].execute(); undoCommand = offCommands[slot]; }
    void undoButtonWasPushed() { System.out.print("[UNDO] "); undoCommand.undo(); }
}

public class Main {
    public static void main(String[] args) {
        RemoteControlWithUndo remote = new RemoteControlWithUndo();
        CeilingFan fan = new CeilingFan("Living Room");

        remote.setCommand(0, new CeilingFanMediumCommand(fan), new CeilingFanOffCommand(fan));
        remote.setCommand(1, new CeilingFanHighCommand(fan),   new CeilingFanOffCommand(fan));

        remote.onButtonWasPushed(0);      // medium
        remote.offButtonWasPushed(0);     // off
        remote.undoButtonWasPushed();     // back to medium

        remote.onButtonWasPushed(1);      // high
        remote.undoButtonWasPushed();     // back to medium
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Living Room ceiling fan is on medium
Living Room ceiling fan is off
[UNDO] Living Room ceiling fan is on medium
Living Room ceiling fan is on high
[UNDO] Living Room ceiling fan is on medium
```

**Viva:**
- What does the Command pattern encapsulate? (a request as an object)
- How is undo implemented? (store previous state)
- What is a null object (`NoCommand`)?

---

## Q3. Chain of Responsibility - Loan approval

**Problem:** Loan of $1000 -> Manager, $10,000 -> Senior Manager, $100,000 -> Director. Chain: Manager -> Senior Manager -> Director.

**Idea:** Each `Approver` handles the request if the amount is within its limit; otherwise it passes it to `next`. The sender doesn't know who handles it.

**File:** `Main.java`

```java
// ----- Handler -----
abstract class Approver {
    protected Approver next;
    protected final String title;
    protected final double limit;

    Approver(String title, double limit) { this.title = title; this.limit = limit; }

    Approver setNext(Approver next) { this.next = next; return next; }   // returns next -> chaining

    void processLoan(double amount) {
        if (amount <= limit) {
            System.out.println("Loan of $" + (long) amount + " approved by " + title);
        } else if (next != null) {
            System.out.println(title + " cannot approve $" + (long) amount + " -> passing on");
            next.processLoan(amount);
        } else {
            System.out.println("Loan of $" + (long) amount + " REJECTED: exceeds all limits");
        }
    }
}

class Manager       extends Approver { Manager()       { super("Manager",        1000);   } }
class SeniorManager extends Approver { SeniorManager() { super("Senior Manager", 10000);  } }
class Director      extends Approver { Director()      { super("Director",       100000); } }

public class Main {
    public static void main(String[] args) {
        Approver manager = new Manager();
        manager.setNext(new SeniorManager()).setNext(new Director());   // Manager -> Senior -> Director

        double[] loans = {500, 1000, 5000, 10000, 50000, 100000, 500000};
        for (double amt : loans) {
            manager.processLoan(amt);
            System.out.println();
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
Loan of $500 approved by Manager

Loan of $1000 approved by Manager

Manager cannot approve $5000 -> passing on
Loan of $5000 approved by Senior Manager

Manager cannot approve $10000 -> passing on
Loan of $10000 approved by Senior Manager

Manager cannot approve $50000 -> passing on
Senior Manager cannot approve $50000 -> passing on
Loan of $50000 approved by Director

Manager cannot approve $100000 -> passing on
Senior Manager cannot approve $100000 -> passing on
Loan of $100000 approved by Director

Manager cannot approve $500000 -> passing on
Senior Manager cannot approve $500000 -> passing on
Loan of $500000 REJECTED: exceeds all limits
```

**Viva:**
- How does the pattern decouple sender and receiver?
- What if no handler can process the request? (rejected / default)
- Real-life uses? (servlet filters, exception handling, event bubbling)

---
