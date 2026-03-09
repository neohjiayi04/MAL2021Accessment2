package com.example.demo;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.time.LocalDate;

@Configuration
public class DataSeeder {
    @Bean
    CommandLineRunner seedData(StudentRepository studentRepo,
                               InstructorRepository instructorRepo,
                               CourseRepository courseRepo,
                               EnrollmentRepository enrollmentRepo) {
        return args -> {

            // Instructors
            Instructor alice = instructorRepo.save(new Instructor("Alice Johnson",  "alice@lms.com"));
            Instructor bob   = instructorRepo.save(new Instructor("Bob Williams",   "bob@lms.com"));
            Instructor carol = instructorRepo.save(new Instructor("Carol Martinez", "carol@lms.com"));
            instructorRepo.save(new Instructor("Dave Brown",     "dave@lms.com")); // no enrollments

            // Courses
            Course java101  = courseRepo.save(new Course("Java Programming 101", "Intro to Java",  alice));
            Course webDev   = courseRepo.save(new Course("Web Development",      "HTML/CSS/JS",    alice));
            Course dbDesign = courseRepo.save(new Course("Database Design",      "SQL basics",     bob));
            Course aiBasics = courseRepo.save(new Course("AI Fundamentals",      "Intro to AI/ML", carol));
            Course networks = courseRepo.save(new Course("Computer Networks",    "TCP/IP",         bob));

            // Students
            Student emma   = studentRepo.save(new Student("Emma Thompson",  "emma@student.com"));
            Student liam   = studentRepo.save(new Student("Liam Garcia",    "liam@student.com"));
            Student olivia = studentRepo.save(new Student("Olivia Davis",   "olivia@student.com"));
            Student noah   = studentRepo.save(new Student("Noah Wilson",    "noah@student.com"));
            Student sophia = studentRepo.save(new Student("Sophia Moore",   "sophia@student.com"));
            Student james  = studentRepo.save(new Student("James Anderson", "james@student.com")); // inactive

            // Active enrollments
            enrollmentRepo.save(new Enrollment(emma,   java101,  LocalDate.of(2024, 1, 10), true));
            enrollmentRepo.save(new Enrollment(emma,   webDev,   LocalDate.of(2024, 2,  5), true));
            enrollmentRepo.save(new Enrollment(emma,   dbDesign, LocalDate.of(2024, 3, 20), true));
            enrollmentRepo.save(new Enrollment(liam,   java101,  LocalDate.of(2024, 1, 15), true));
            enrollmentRepo.save(new Enrollment(liam,   aiBasics, LocalDate.of(2024, 4,  1), true));
            enrollmentRepo.save(new Enrollment(olivia, webDev,   LocalDate.of(2024, 2, 10), true));
            enrollmentRepo.save(new Enrollment(olivia, networks, LocalDate.of(2024, 3,  5), true));
            enrollmentRepo.save(new Enrollment(noah,   dbDesign, LocalDate.of(2024, 1, 20), true));
            enrollmentRepo.save(new Enrollment(sophia, java101,  LocalDate.of(2024, 4, 15), true));

            // Inactive enrollments
            enrollmentRepo.save(new Enrollment(noah,  aiBasics, LocalDate.of(2023, 9, 1), false));
            enrollmentRepo.save(new Enrollment(james, webDev,   LocalDate.of(2023, 6, 1), false));

            System.out.println("Sample data seeded successfully!");
            System.out.println("   4 instructors | 5 courses | 6 students | 11 enrollments");
        };
    }
}
