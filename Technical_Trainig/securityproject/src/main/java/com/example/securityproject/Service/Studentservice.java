package com.example.securityproject.Service;

import com.example.securityproject.model.Student;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class Studentservice {
    List<Student> arr=new ArrayList<Student>();
    public String addstudent(Student student) {
        arr.add(student);
        return "success";

    }
}
