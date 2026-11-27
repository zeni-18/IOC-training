package com.example.SpringJpaAi.repository;

import com.example.SpringJpaAi.model.Student;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface StudentRepository extends MongoRepository<Student, String> {

    // Find students by department
    List<Student> findByDepartment(String department);

    // Find students by name
    List<Student> findByName(String name);

    // Find students older than a given age
    List<Student> findByAgeGreaterThan(int age);
}