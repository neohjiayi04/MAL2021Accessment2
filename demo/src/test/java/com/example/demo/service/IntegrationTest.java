package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional  // ← rolls back after EACH test, so tests don't affect each other
public class IntegrationTest {

    @Autowired
    private LmsService lmsService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private InstructorRepository instructorRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    // ✅ Clear ALL seeded data before each test so we start fresh
    @BeforeEach
    void clearDatabase() {
        enrollmentRepository.deleteAll();
        courseRepository.deleteAll();
        studentRepository.deleteAll();
        instructorRepository.deleteAll();
    }

    // ── F1 ────────────────────────────────────────────────────────────────────

    @Test
    void testGetEnrollmentsByStudentId() {
        // Arrange
        Instructor instructor = instructorRepository.save(new Instructor("Alice Johnson", "alice@lms.com"));
        Course course = courseRepository.save(new Course("Java 101", "Intro to Java", instructor));
        Student student = studentRepository.save(new Student("Emma Thompson", "emma@student.com"));
        Enrollment enrollment = enrollmentRepository.save(
                new Enrollment(student, course, LocalDate.of(2024, 1, 10), true));

        // Act
        List<Enrollment> result = lmsService.getEnrollmentsByStudentId(student.getId());

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        // Check repository directly
        Enrollment repositoryCheck = enrollmentRepository.findById(enrollment.getId()).orElseThrow();
        assertEquals(student.getId(), repositoryCheck.getStudent().getId());
    }

    // ── F2 ────────────────────────────────────────────────────────────────────

    @Test
    void testGetActiveStudents() {
        // Arrange
        Instructor instructor = instructorRepository.save(new Instructor("Alice Johnson", "alice@lms.com"));
        Course course = courseRepository.save(new Course("Java 101", "Intro to Java", instructor));
        Student activeStudent = studentRepository.save(new Student("Emma Thompson", "emma@student.com"));
        Student inactiveStudent = studentRepository.save(new Student("James Anderson", "james@student.com"));

        enrollmentRepository.save(new Enrollment(activeStudent, course, LocalDate.of(2024, 1, 10), true));
        enrollmentRepository.save(new Enrollment(inactiveStudent, course, LocalDate.of(2023, 6, 1), false));

        // Act
        List<Student> result = lmsService.getActiveStudents();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());  // ✅ Only Emma, not James
        assertEquals("Emma Thompson", result.get(0).getName());

        // Check repository directly
        Student repositoryCheck = studentRepository.findById(activeStudent.getId()).orElseThrow();
        assertEquals("emma@student.com", repositoryCheck.getEmail());
    }

    // ── F3 ────────────────────────────────────────────────────────────────────

    @Test
    void testGetMostActiveInstructor() {
        // Arrange
        Instructor alice = instructorRepository.save(new Instructor("Alice Johnson", "alice@lms.com"));
        Instructor bob   = instructorRepository.save(new Instructor("Bob Williams",  "bob@lms.com"));

        Course course1 = courseRepository.save(new Course("Java 101",  "Intro",    alice));
        Course course2 = courseRepository.save(new Course("Web Dev",   "HTML/CSS", alice));
        Course course3 = courseRepository.save(new Course("Databases", "SQL",      bob));

        Student s1 = studentRepository.save(new Student("Emma Thompson", "emma@student.com"));
        Student s2 = studentRepository.save(new Student("Liam Garcia",   "liam@student.com"));

        enrollmentRepository.save(new Enrollment(s1, course1, LocalDate.of(2024, 1, 10), true));
        enrollmentRepository.save(new Enrollment(s2, course2, LocalDate.of(2024, 2,  5), true));
        enrollmentRepository.save(new Enrollment(s1, course3, LocalDate.of(2024, 3,  1), true));

        // Act
        Optional<Instructor> result = lmsService.getMostActiveInstructor();

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Alice Johnson", result.get().getName());  // Alice has 2, Bob has 1

        // Check repository directly
        Instructor repositoryCheck = instructorRepository.findById(alice.getId()).orElseThrow();
        assertEquals("alice@lms.com", repositoryCheck.getEmail());
    }

    // ── F4 ────────────────────────────────────────────────────────────────────

    @Test
    void testGetInstructorsWithNoEnrollments() {
        // Arrange
        Instructor alice = instructorRepository.save(new Instructor("Alice Johnson", "alice@lms.com"));
        Instructor dave  = instructorRepository.save(new Instructor("Dave Brown",    "dave@lms.com"));

        Course course = courseRepository.save(new Course("Java 101", "Intro to Java", alice));
        Student student = studentRepository.save(new Student("Emma Thompson", "emma@student.com"));

        enrollmentRepository.save(new Enrollment(student, course, LocalDate.of(2024, 1, 10), true));
        // Dave has no enrollments

        // Act
        List<Instructor> result = lmsService.getInstructorsWithNoEnrollments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());  // ✅ Only Dave
        assertEquals("Dave Brown", result.get(0).getName());

        // Check repository directly
        Instructor repositoryCheck = instructorRepository.findById(dave.getId()).orElseThrow();
        assertEquals("dave@lms.com", repositoryCheck.getEmail());
    }
}
