package com.example.studentmanagement.service;

import com.example.studentmanagement.entity.Student;
import com.example.studentmanagement.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Add student
    public Student addStudent(Student student) {

        validateScores(student);

        if (student.getStudentId() != null &&
                studentRepository.existsById(student.getStudentId())) {
            throw new IllegalArgumentException("Duplicate Student ID");
        }

        return studentRepository.save(student);
    }

    // Validate scores
    private void validateScores(Student student) {

        if (student.getProgrammingScore() == null ||
            student.getMathematicsScore() == null ||
            student.getProgrammingScore() < 0 ||
            student.getProgrammingScore() > 100 ||
            student.getMathematicsScore() < 0 ||
            student.getMathematicsScore() > 100) {

            throw new IllegalArgumentException(
                    "Scores must be between 0 and 100"
            );
        }
    }

    // Get all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // Get student by ID
    public Student getStudentById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    // Search by email
    public Student getStudentByEmail(String email) {
        return studentRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    // Search by course
    public List<Student> getStudentsByCourse(String courseName) {
        return studentRepository.findByCourseName(courseName);
    }

    // Update student
    public Student updateStudent(Long id, Student updatedStudent) {

        validateScores(updatedStudent);

        Student student = getStudentById(id);

        student.setStudentName(updatedStudent.getStudentName());
        student.setEmail(updatedStudent.getEmail());
        student.setCourseName(updatedStudent.getCourseName());
        student.setProgrammingScore(updatedStudent.getProgrammingScore());
        student.setMathematicsScore(updatedStudent.getMathematicsScore());
        student.setTechnicalSkills(updatedStudent.getTechnicalSkills());

        return studentRepository.save(student);
    }

    // Delete student
    public void deleteStudent(Long id) {
        studentRepository.deleteById(id);
    }

    // Calculate average
    public double calculateAverage(Student student) {
        return (student.getProgrammingScore()
                + student.getMathematicsScore()) / 2;
    }

    // Performance category
    public String getPerformanceCategory(Student student) {

        double average = calculateAverage(student);

        if (average >= 85) {
            return "Excellent";
        } else if (average >= 70) {
            return "Good";
        } else if (average >= 50) {
            return "Satisfactory";
        } else {
            return "Needs Improvement";
        }
    }

    // Stronger subject
    public String getStrongerSubject(Student student) {

        if (student.getProgrammingScore() > student.getMathematicsScore()) {
            return "Programming";
        } else if (student.getMathematicsScore() > student.getProgrammingScore()) {
            return "Mathematics";
        } else {
            return "Both are equal";
        }
    }

    // Merit list
    public List<Student> getMeritList() {

        return studentRepository.findAll()
                .stream()
                .sorted(Comparator
                        .comparingDouble(this::calculateAverage)
                        .reversed())
                .toList();
    }

    // Programming improvement needed and Mathematics >= 75
    public List<Student> getStudentsNeedingProgrammingImprovement() {

        return studentRepository.findAll()
                .stream()
                .filter(s -> s.getProgrammingScore() < 50
                        && s.getMathematicsScore() >= 75)
                .toList();
    }

    // Students having same technical skill
    public List<Student> getStudentsWithSameSkills() {

        List<Student> students = studentRepository.findAll();

        return students.stream()
                .filter(student -> students.stream()
                        .anyMatch(other ->
                                !student.getStudentId()
                                        .equals(other.getStudentId())
                                && student.getTechnicalSkills() != null
                                && other.getTechnicalSkills() != null
                                && student.getTechnicalSkills().stream()
                                .anyMatch(other.getTechnicalSkills()::contains)))
                .toList();
    }
}