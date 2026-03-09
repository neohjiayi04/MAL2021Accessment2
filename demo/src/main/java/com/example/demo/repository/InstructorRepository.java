package com.example.demo.repository;

import com.example.demo.model.Instructor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface InstructorRepository extends JpaRepository<Instructor, Long> {
    Optional<Instructor> findByEmail(String email);

    @Query("SELECT i FROM Instructor i WHERE i NOT IN " +
            "(SELECT DISTINCT e.course.instructor FROM Enrollment e WHERE e.active = true)")
    List<Instructor> findInstructorsWithNoEnrollments();

    @Query("SELECT e.course.instructor, COUNT(e) as cnt FROM Enrollment e " +
            "WHERE e.active = true GROUP BY e.course.instructor ORDER BY cnt DESC")
    List<Object[]> findMostActiveInstructor();
}