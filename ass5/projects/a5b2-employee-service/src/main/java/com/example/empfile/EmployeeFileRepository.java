package com.example.empfile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

// Stores each employee as one line:  eno|ename|designation|deptName|salary
@Repository
public class EmployeeFileRepository {

    private final Path file;

    public EmployeeFileRepository(@Value("${employee.file:employees.txt}") String fileName) {
        this.file = Path.of(fileName);
    }

    public synchronized void save(Employee e) {
        String line = e.eno() + "|" + clean(e.ename()) + "|" + clean(e.designation()) + "|"
                    + clean(e.deptName()) + "|" + e.salary() + System.lineSeparator();
        try {
            Files.writeString(file, line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }

    public synchronized List<Employee> findAll() {
        List<Employee> list = new ArrayList<>();
        if (!Files.exists(file)) return list;
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                if (line.isBlank()) continue;
                String[] p = line.split("\\|");
                list.add(new Employee(Integer.parseInt(p[0]), p[1], p[2], p[3], Double.parseDouble(p[4])));
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
        return list;
    }

    private String clean(String s) { return s.replace("|", "/").trim(); }
}
