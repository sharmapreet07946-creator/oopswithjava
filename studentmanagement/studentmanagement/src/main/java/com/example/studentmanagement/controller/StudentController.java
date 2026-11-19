package com.example.studentmanagement.controller;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.service.StudentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // 1. Add Student
    @PostMapping
    public Student addStudent(@RequestBody Student student) {
        return studentService.addStudent(student);
    }

    // 2. Get All Students
    @GetMapping
    public List<Student> getAllStudents() {
        return studentService.getAllStudents();
    }

    // 3. Get Student by ID
    // 3. Get Student by ID
@GetMapping("/id/{id}")
public Student getStudentById(@PathVariable Long id) {
    return studentService.getStudentById(id);
}

    // 4. Search by Email
    @GetMapping("/email/{email}")
    public Student getStudentByEmail(@PathVariable String email) {
        return studentService.getStudentByEmail(email);
    }

    // 5. Search by Course
    @GetMapping("/course/{courseName}")
    public List<Student> getStudentsByCourse(@PathVariable String courseName) {
        return studentService.getStudentsByCourse(courseName);
    }

    // 6. Update Student
    @PutMapping("/{id}")
    public Student updateStudent(
            @PathVariable Long id,
            @RequestBody Student student) {
        return studentService.updateStudent(id, student);
    }

    // 7. Delete Student
    @DeleteMapping("/{id}")
    public String deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return "Student deleted successfully";
    }

    // 8. Merit List
    @GetMapping("/merit-list")
    public List<Student> getMeritList() {
        return studentService.getMeritList();
    }

    // 9. Programming Improvement Required
    @GetMapping("/programming-improvement")
    public List<Student> getStudentsNeedingProgrammingImprovement() {
        return studentService.getStudentsNeedingProgrammingImprovement();
    }

    // 10. Students with Same Technical Skills
    @GetMapping("/same-skills")
    public List<Student> getStudentsWithSameSkills() {
        return studentService.getStudentsWithSameSkills();
    }
}