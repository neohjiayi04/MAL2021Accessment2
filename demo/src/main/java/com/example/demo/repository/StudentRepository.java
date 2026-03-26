package com.example.demo.repository;

import com.example.demo.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmail(String email);

    @Query("SELECT DISTINCT e.student FROM Enrollment e WHERE e.active = true")
    List<Student> findActiveStudents();

    // Find active students enrolled in a specific course
    @Query("SELECT DISTINCT e.student FROM Enrollment e " +
            "WHERE e.course.id = :courseId AND e.active = true")
    List<Student> findActiveStudentsByCourseId(@Param("courseId") Long courseId);
}