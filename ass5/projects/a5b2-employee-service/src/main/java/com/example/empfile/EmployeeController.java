package com.example.empfile;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeFileRepository repository;

    public EmployeeController(EmployeeFileRepository repository) { this.repository = repository; }

    // Accept employee details from the user and store them in the flat file
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Employee add(@RequestBody Employee e) {
        if (e.ename() == null || e.ename().isBlank() || e.designation() == null
                || e.deptName() == null || e.salary() < 0)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "All fields are required");

        boolean exists = repository.findAll().stream().anyMatch(x -> x.eno() == e.eno());
        if (exists)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Employee number already exists");

        repository.save(e);
        return e;
    }

    @GetMapping
    public List<Employee> all() { return repository.findAll(); }

    @GetMapping("/{eno}")
    public Employee one(@PathVariable int eno) {
        return repository.findAll().stream().filter(x -> x.eno() == eno).findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found"));
    }

    // Used again in Assignment 6: all employees of one department
    @GetMapping("/dept/{deptName}")
    public List<Employee> byDepartment(@PathVariable String deptName) {
        return repository.findAll().stream()
                .filter(x -> x.deptName().equalsIgnoreCase(deptName))
                .toList();
    }
}
