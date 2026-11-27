package com.example.SpringJpaAi.service;

import com.example.SpringJpaAi.model.Student;
import com.example.SpringJpaAi.repository.StudentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // CREATE
    public Student addStudent(Student student) {
        return studentRepository.save(student);
    }

    // READ ALL
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // READ BY ID
    public Student getStudentById(String id) {
        return studentRepository.findById(id).orElse(null);
    }

    // SEARCH BY DEPARTMENT
    public List<Student> getStudentsByDepartment(String department) {
        return studentRepository.findByDepartment(department);
    }

    // SEARCH BY NAME
    public List<Student> getStudentsByName(String name) {
        return studentRepository.findByName(name);
    }

    // SEARCH BY AGE
    public List<Student> getStudentsAboveAge(int age) {
        return studentRepository.findByAgeGreaterThan(age);
    }

    // UPDATE
    public Student updateStudent(String id, Student student) {
        return studentRepository.findById(id).map(existingStudent -> {
            existingStudent.setName(student.getName());
            existingStudent.setDepartment(student.getDepartment());
            existingStudent.setAge(student.getAge());

            return studentRepository.save(existingStudent);
        }).orElse(null);
    }

    // DELETE
    public void deleteStudent(String id) {
        studentRepository.deleteById(id);
    }
}