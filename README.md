# SADP - Software Architecture & Design Pattern (MSCOSDSC304 Lab)

All lab-book programs with code, run steps, output and viva points.

| Assignment | Topic | Files | Tested? |
|---|---|---|---|
| 1 | SOLID + MVC | `ass1/seta.md` `setb.md` `setc.md` | SOLID programs: compiled + run. MVC: Model run, servlet compile-checked |
| 2 | Creational patterns | `ass2/seta.md` `setb.md` `setc.md` | compiled + run |
| 3 | Structural patterns | `ass3/seta.md` `setb.md` `setc.md` | compiled + run |
| 4 | Behavioral patterns | `ass4/seta.md` `setb.md` `setc.md` | compiled + run |
| 5 | Spring Framework | `ass5/setup.md` + `seta.md` `setb.md` `setc.md` | syntax-checked only - **run once at home** |
| 6 | Microservices | `ass6/setup.md` + `seta.md` `setb.md` `setc.md` | syntax-checked only - **run once at home** |

Assignments 1(Q2 onwards), 2, 3, 4: every program is a single `Main.java` -> `javac Main.java && java Main`.
Assignments 5 and 6 (and 1-Q1 MVC): complete Maven/Eclipse projects are in `ass5/projects/`, `ass6/projects/`, `ass1/projects/`.

## Read in terminal (Ubuntu)

```bash
curl -s https://raw.githubusercontent.com/cpuking/SADP/main/ass2/seta.md | less
curl -s https://raw.githubusercontent.com/cpuking/SADP/main/ass5/setup.md | less
```

Nicer colours: `sudo apt install bat` then `... | batcat -l md`

## Shortcuts

```bash
curl -s https://raw.githubusercontent.com/cpuking/SADP/main/sadp.sh >> ~/.bashrc && source ~/.bashrc
sadp 2 a        # read Assignment 2 Set A
sadp 2 a 3      # only Q3
sadprun 2 a 3   # download Q3, compile, run   (single-file Java programs only)
```

`sadprun` works for Assignment 1 (Q2 onwards), 2, 3, 4. Assignment 1-Q1, 5 and 6 are multi-file projects: read them with `sadp` and open the folder in `projects/`.

## Get a Spring project on your machine

```bash
git clone https://github.com/cpuking/SADP.git
cd SADP/ass5/projects/a5a1-hr-app && mvn spring-boot:run
```

## Revision tip
`sadp 3 b 2`, read only the **Idea**, close it, then type the code from memory and compare.
