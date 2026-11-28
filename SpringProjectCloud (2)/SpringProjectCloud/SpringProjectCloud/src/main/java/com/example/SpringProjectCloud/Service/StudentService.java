package com.example.SpringProjectCloud.Service;

import com.example.SpringProjectCloud.Model.Student;
import com.example.SpringProjectCloud.Repository.StudentRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepo studentRepo;

    public StudentService(StudentRepo studentRepo) {
        this.studentRepo = studentRepo;
    }

    public List<Student> getStudents() {
        return studentRepo.findAll();
    }

    public Optional<Student> getStudentById(int id) {
        return studentRepo.findById(id);
    }

    public Student addStudent(Student student) {
        return studentRepo.save(student);
    }

    public String updateStudent(int id, Student updatedStudent) {
        Optional<Student> optionalStudent = studentRepo.findById(id);

        if (optionalStudent.isPresent()) {
            Student student = optionalStudent.get();

            student.setName(updatedStudent.getName());
            student.setGender(updatedStudent.getGender());
            student.setTechnology(updatedStudent.getTechnology());

            studentRepo.save(student);
            return "Updated successfully";
        }

        return "Student not found";
    }

    public String deleteStudent(int id) {
        if (studentRepo.existsById(id)) {
            studentRepo.deleteById(id);
            return "Deleted successfully";
        }

        return "Student not found";
    }
}