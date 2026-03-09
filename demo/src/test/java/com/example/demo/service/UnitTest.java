package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UnitTest {
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private InstructorRepository instructorRepository;
    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private LmsService lmsService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    //f1
    @Test
    void testGetEnrollmentsByStudentId() {
        //arrange
        Student student = new Student("Emma Thompson", "emma@student.com");
        Instructor instructor = new Instructor("Alice Johnson", "alice@lms.com");
        Course course = new Course("Java 101", "Intro to Java", instructor);
        Enrollment enrollment = new Enrollment(student, course, LocalDate.of(2026, 1, 10), true);

        when(enrollmentRepository.findByStudentId(1L)).thenReturn(List.of(enrollment));

        //act
        List<Enrollment> result = lmsService.getEnrollmentByStudentId(1L);

        //assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Emma Thompson", result.get(0).getStudent().getName());

        verify(enrollmentRepository, times(1)).findByStudentId(1L);
    }

    @Test
    void testGetEnrollmentsByStudentId_noEnrollments() {
        // Arrange
        when(enrollmentRepository.findByStudentId(99L)).thenReturn(List.of());

        // Act
        List<Enrollment> result = lmsService.getEnrollmentByStudentId(99L);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    //f2
    @Test
    void testGetActiveStudents() {
        // Arrange
        Student student1 = new Student("Emma Thompson", "emma@student.com");
        Student student2 = new Student("Liam Garcia", "liam@student.com");

        when(studentRepository.findActiveStudents()).thenReturn(List.of(student1, student2));

        // Act
        List<Student> result = lmsService.getActiveStudents();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Emma Thompson", result.get(0).getName());

        verify(studentRepository, times(1)).findActiveStudents();
    }

    @Test
    void testGetActiveStudents_noActiveStudents() {
        // Arrange
        when(studentRepository.findActiveStudents()).thenReturn(List.of());
        // Act
        List<Student> result = lmsService.getActiveStudents();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    //f3
    @Test
    void testGetMostActiveInstructor() {
        // Arrange
        Instructor instructor = new Instructor("Alice Johnson", "alice@lms.com");
        Object[] row = new Object[]{instructor, 5L};

        List<Object[]>mockResult=new ArrayList<>();
        mockResult.add(row);
        when(instructorRepository.findMostActiveInstructor()).thenReturn(mockResult);

        // Act
        Optional<Instructor> result = lmsService.getMostActiveInstructor();

        // Assert
        assertTrue(result.isPresent());
        assertEquals("Alice Johnson", result.get().getName());

        verify(instructorRepository, times(1)).findMostActiveInstructor();
    }

    @Test
    void testGetMostActiveInstructor_noEnrollments() {
        // Arrange
        when(instructorRepository.findMostActiveInstructor()).thenReturn(List.of());

        // Act
        Optional<Instructor> result = lmsService.getMostActiveInstructor();

        // Assert
        assertFalse(result.isPresent());
    }

    //f4
    @Test
    void testGetInstructorsWithNoEnrollments() {
        // Arrange
        Instructor instructor = new Instructor("Dave Brown", "dave@lms.com");

        when(instructorRepository.findInstructorsWithNoEnrollments()).thenReturn(List.of(instructor));

        // Act
        List<Instructor> result = lmsService.getInstructorsWithNoEnrollments();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Dave Brown", result.get(0).getName());

        verify(instructorRepository, times(1)).findInstructorsWithNoEnrollments();
    }

    @Test
    void testGetInstructorsWithNoEnrollments_allHaveEnrollments() {
        // Arrange
        when(instructorRepository.findInstructorsWithNoEnrollments()).thenReturn(List.of());

        // Act
        List<Instructor> result = lmsService.getInstructorsWithNoEnrollments();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}



