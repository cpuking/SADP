# SADP - Software Architecture & Design Pattern (MSCOSDSC304 Lab)

All lab-book programs with code, run steps, real output and viva points.
Every program is a single `Main.java` -> `javac Main.java && java Main`.

| Assignment | Topic | Files |
|---|---|---|
| 1 | SOLID + MVC | *coming soon* |
| 2 | Creational patterns | `ass2/seta.md` `ass2/setb.md` `ass2/setc.md` |
| 3 | Structural patterns | `ass3/seta.md` `ass3/setb.md` `ass3/setc.md` |
| 4 | Behavioral patterns | `ass4/seta.md` `ass4/setb.md` `ass4/setc.md` |
| 5 | Spring Framework | *coming soon* |
| 6 | Microservices | *coming soon* |

## Read in terminal (Ubuntu)

```bash
curl -s https://raw.githubusercontent.com/cpuking/SADP/main/ass2/seta.md | less
```

Nicer: `sudo apt install bat` then `... | batcat -l md`

## Shortcuts

```bash
curl -s https://raw.githubusercontent.com/cpuking/SADP/main/sadp.sh >> ~/.bashrc && source ~/.bashrc
sadp 2 a        # read Assignment 2 Set A
sadp 2 a 3      # only Q3
sadprun 2 a 3   # download Q3, compile, run
```

## Quiz yourself (revision tip)
`sadp 3 b 2`, read only the **Idea**, close it, then type the code from memory and compare.
