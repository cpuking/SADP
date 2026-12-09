# Assignment 4: Behavioral Design Patterns - Set B

> Setup (once): `sudo apt install default-jdk` -> check with `javac -version`
> Run any program: save the code as `Main.java`, then
> `javac Main.java && java Main`

---

## Q1. Memento - Gumball Machine

**Problem:** Gumball machine with instance variable holding current state; handle insert quarter, remove (eject) quarter, turn crank, display gumball; use Memento.

**Idea:** `GumballMachine` (originator) keeps `State` + `count`. `save()` returns a `Memento`; `restore()` rolls the machine back. `Caretaker` stores the memento without looking inside.

**File:** `Main.java`

```java
// States of the gumball machine
enum State { SOLD_OUT, NO_QUARTER, HAS_QUARTER, SOLD }

// ----- Memento: snapshot of the machine's internal state -----
class Memento {
    private final State state;
    private final int count;
    Memento(State state, int count) { this.state = state; this.count = count; }
    State getState() { return state; }
    int getCount() { return count; }
}

// ----- Originator -----
class GumballMachine {
    private State state = State.SOLD_OUT;   // instance variable holding current state
    private int count = 0;

    GumballMachine(int count) {
        this.count = count;
        if (count > 0) state = State.NO_QUARTER;
    }

    void insertQuarter() {
        switch (state) {
            case HAS_QUARTER: System.out.println("You can't insert another quarter"); break;
            case NO_QUARTER:  state = State.HAS_QUARTER; System.out.println("You inserted a quarter"); break;
            case SOLD_OUT:    System.out.println("You can't insert a quarter, the machine is sold out"); break;
            case SOLD:        System.out.println("Please wait, we're already giving you a gumball"); break;
        }
    }

    void ejectQuarter() {
        switch (state) {
            case HAS_QUARTER: System.out.println("Quarter returned"); state = State.NO_QUARTER; break;
            case NO_QUARTER:  System.out.println("You haven't inserted a quarter"); break;
            case SOLD:        System.out.println("Sorry, you already turned the crank"); break;
            case SOLD_OUT:    System.out.println("You can't eject, you haven't inserted a quarter yet"); break;
        }
    }

    void turnCrank() {
        switch (state) {
            case HAS_QUARTER:
                System.out.println("You turned...");
                state = State.SOLD;
                dispense();
                break;
            case NO_QUARTER:  System.out.println("You turned but there's no quarter"); break;
            case SOLD:        System.out.println("Turning twice doesn't get you another gumball!"); break;
            case SOLD_OUT:    System.out.println("You turned, but there are no gumballs"); break;
        }
    }

    private void dispense() {
        System.out.println("A gumball comes rolling out the slot...");
        count--;
        if (count == 0) {
            System.out.println("Oops, out of gumballs!");
            state = State.SOLD_OUT;
        } else {
            state = State.NO_QUARTER;
        }
    }

    void displayGumball() {
        System.out.println("   [Machine] state = " + state + ", gumballs = " + count);
    }

    Memento save()              { return new Memento(state, count); }
    void restore(Memento m)     { state = m.getState(); count = m.getCount(); }
}

// ----- Caretaker -----
class Caretaker {
    private Memento saved;
    void backup(GumballMachine g) { saved = g.save(); System.out.println(">> State saved"); }
    void undo(GumballMachine g)   { if (saved != null) { g.restore(saved); System.out.println(">> State restored"); } }
}

public class Main {
    public static void main(String[] args) {
        GumballMachine machine = new GumballMachine(5);
        Caretaker caretaker = new Caretaker();
        machine.displayGumball();

        machine.insertQuarter();
        machine.turnCrank();
        machine.displayGumball();

        caretaker.backup(machine);          // snapshot: NO_QUARTER, 4 gumballs

        machine.insertQuarter();
        machine.turnCrank();
        machine.insertQuarter();
        machine.ejectQuarter();
        machine.displayGumball();           // 3 gumballs

        caretaker.undo(machine);            // go back to the snapshot
        machine.displayGumball();           // 4 gumballs again
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
   [Machine] state = NO_QUARTER, gumballs = 5
You inserted a quarter
You turned...
A gumball comes rolling out the slot...
   [Machine] state = NO_QUARTER, gumballs = 4
>> State saved
You inserted a quarter
You turned...
A gumball comes rolling out the slot...
You inserted a quarter
Quarter returned
   [Machine] state = NO_QUARTER, gumballs = 3
>> State restored
   [Machine] state = NO_QUARTER, gumballs = 4
```

**Viva:**
- Three roles of Memento? (Originator, Memento, Caretaker)
- How does Memento preserve encapsulation?
- Memento vs Command-undo?
- What are the four states of the machine?

---

## Q2. Command - Remote Control

**Problem:** Implement the Command pattern to test a Remote Control.

**Idea:** Invoker = `RemoteControl` (slots with on/off commands); Receivers = `Light`, `GarageDoor`, `Stereo`; each action is wrapped in a command object so the remote never knows what it controls.

**File:** `Main.java`

```java
// ----- Command -----
interface Command { void execute(); }

// ----- Receivers -----
class Light {
    private final String location;
    Light(String location) { this.location = location; }
    void on()  { System.out.println(location + " light is ON"); }
    void off() { System.out.println(location + " light is OFF"); }
}
class GarageDoor {
    void up()   { System.out.println("Garage door is OPEN"); }
    void down() { System.out.println("Garage door is CLOSED"); }
}
class Stereo {
    void on()  { System.out.println("Stereo is ON"); }
    void off() { System.out.println("Stereo is OFF"); }
    void setCD()     { System.out.println("Stereo is set for CD input"); }
    void setVolume(int v) { System.out.println("Stereo volume set to " + v); }
}

// ----- Concrete Commands -----
class LightOnCommand implements Command {
    private final Light light;
    LightOnCommand(Light l) { light = l; }
    public void execute() { light.on(); }
}
class LightOffCommand implements Command {
    private final Light light;
    LightOffCommand(Light l) { light = l; }
    public void execute() { light.off(); }
}
class GarageDoorUpCommand implements Command {
    private final GarageDoor door;
    GarageDoorUpCommand(GarageDoor d) { door = d; }
    public void execute() { door.up(); }
}
class GarageDoorDownCommand implements Command {
    private final GarageDoor door;
    GarageDoorDownCommand(GarageDoor d) { door = d; }
    public void execute() { door.down(); }
}
class StereoOnWithCDCommand implements Command {
    private final Stereo stereo;
    StereoOnWithCDCommand(Stereo s) { stereo = s; }
    public void execute() { stereo.on(); stereo.setCD(); stereo.setVolume(11); }
}
class StereoOffCommand implements Command {
    private final Stereo stereo;
    StereoOffCommand(Stereo s) { stereo = s; }
    public void execute() { stereo.off(); }
}
class NoCommand implements Command {          // Null Object
    public void execute() { }
}

// ----- Invoker -----
class RemoteControl {
    private final Command[] onCommands = new Command[3];
    private final Command[] offCommands = new Command[3];

    RemoteControl() {
        Command none = new NoCommand();
        for (int i = 0; i < 3; i++) { onCommands[i] = none; offCommands[i] = none; }
    }
    void setCommand(int slot, Command on, Command off) { onCommands[slot] = on; offCommands[slot] = off; }
    void onButtonWasPushed(int slot)  { onCommands[slot].execute(); }
    void offButtonWasPushed(int slot) { offCommands[slot].execute(); }
}

public class Main {
    public static void main(String[] args) {
        RemoteControl remote = new RemoteControl();

        Light livingRoomLight = new Light("Living Room");
        GarageDoor garageDoor = new GarageDoor();
        Stereo stereo = new Stereo();

        remote.setCommand(0, new LightOnCommand(livingRoomLight), new LightOffCommand(livingRoomLight));
        remote.setCommand(1, new GarageDoorUpCommand(garageDoor), new GarageDoorDownCommand(garageDoor));
        remote.setCommand(2, new StereoOnWithCDCommand(stereo),   new StereoOffCommand(stereo));

        remote.onButtonWasPushed(0);
        remote.offButtonWasPushed(0);
        remote.onButtonWasPushed(1);
        remote.offButtonWasPushed(1);
        remote.onButtonWasPushed(2);
        remote.offButtonWasPushed(2);
    }
}
```

**Run:**

```bash
javac Main.java && java Main
```

**Output:**

```text
Living Room light is ON
Living Room light is OFF
Garage door is OPEN
Garage door is CLOSED
Stereo is ON
Stereo is set for CD input
Stereo volume set to 11
Stereo is OFF
```

**Viva:**
- Name Client, Invoker, Receiver, Command here.
- How can commands be queued or logged? (they're objects)
- What is a macro command?

---
