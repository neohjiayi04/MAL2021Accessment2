package com.example.demo.controller;

import com.example.demo.model.Course;
import com.example.demo.model.Enrollment;
import com.example.demo.model.Instructor;
import com.example.demo.model.Student;
import com.example.demo.service.LmsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class LmsController {

    private final LmsService lmsService;

    @Autowired
    public LmsController(LmsService lmsService) {
        this.lmsService = lmsService;
    }

    // F1 – Get all enrollments for a specific student
    @GetMapping("/students/{studentId}/enrollments")
    public ResponseEntity<?> getStudentEnrollments(@PathVariable Long studentId) {
        if (!lmsService.studentExists(studentId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Student " + studentId + " not found"));
        }
        return ResponseEntity.ok(lmsService.getEnrollmentByStudentId(studentId));
    }

    // F2 – Get all active students
    @GetMapping("/students/active")
    public ResponseEntity<List<Student>> getActiveStudents() {
        return ResponseEntity.ok(lmsService.getActiveStudents());
    }

    // F3 – Get the most active instructor
    @GetMapping("/instructors/most-active")
    public ResponseEntity<?> getMostActiveInstructor() {
        Optional<Instructor> instructor = lmsService.getMostActiveInstructor();
        if (instructor.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("message", "No active enrollments found"));
        }
        return ResponseEntity.ok(instructor.get());
    }

    // F4 – Get instructors with no enrollments
    @GetMapping("/instructors/no-enrollments")
    public ResponseEntity<List<Instructor>> getInstructorsWithNoEnrollments() {
        return ResponseEntity.ok(lmsService.getInstructorsWithNoEnrollments());
    }

    // Get students enrolled in a specific course
    @GetMapping("/courses")
    public ResponseEntity<List<Course>> getAllCourses() {
        return ResponseEntity.ok(lmsService.getAllCourses());
    }

    @GetMapping("/courses/{courseId}/students")
    public ResponseEntity<?> getStudentsByCourse(@PathVariable Long courseId) {
        if (!lmsService.courseExists(courseId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Course " + courseId + " not found"));
        }
        return ResponseEntity.ok(lmsService.getStudentsByCourse(courseId));
    }

    // Health check
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}