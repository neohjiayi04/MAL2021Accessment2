package com.example.demo.service;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class LmsService {
    private final StudentRepository studentRepository;
    private final InstructorRepository instructorRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    public LmsService(StudentRepository studentRepository, InstructorRepository instructorRepository, EnrollmentRepository enrollmentRepository, CourseRepository courseRepository){
        this.studentRepository=studentRepository;
        this.instructorRepository=instructorRepository;
        this.enrollmentRepository=enrollmentRepository;
        this.courseRepository=courseRepository;
    }

    //F1 Get all enrollment for a specific student
    public List<Enrollment>getEnrollmentByStudentId(Long studentId){
        return enrollmentRepository.findByStudentId(studentId);
    }

    //f2 get all students with at least one active enrollment
    public List<Student>getActiveStudents(){
        return studentRepository.findActiveStudents();
    }

    //f3 get the instructor with the most active enrollments
    public Optional<Instructor>getMostActiveInstructor(){
        List<Object[]>results=instructorRepository.findMostActiveInstructor();
        if (results.isEmpty()) return Optional.empty();
        return Optional.of((Instructor) results.get(0)[0]);
    }

    //f4 get instructors with zero active enrollments
    public List<Instructor>getInstructorsWithNoEnrollments(){
        return instructorRepository.findInstructorsWithNoEnrollments();
    }

    // Check if student exists (used by controller F1)
    public boolean studentExists(Long studentId) {
        return studentRepository.existsById(studentId);
    }

    // Get all courses (for populating the dropdown)
    public List<Course> getAllCourses() {
        return courseRepository.findAll();
    }

    // Check if course exists
    public boolean courseExists(Long courseId) {
        return courseRepository.existsById(courseId);
    }

    // Get all active students enrolled in a specific course
    public List<Student> getStudentsByCourse(Long courseId) {
        return studentRepository.findActiveStudentsByCourseId(courseId);
    }
}
