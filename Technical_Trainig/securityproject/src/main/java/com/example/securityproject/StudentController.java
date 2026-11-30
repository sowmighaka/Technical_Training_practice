package com.example.securityproject;
import com.example.securityproject.Service.Studentservice;
import com.example.securityproject.Service.UserService;
import com.example.securityproject.model.Student;
import com.example.securityproject.model.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StudentController {

    @Autowired
    Studentservice studentservice;
    @Autowired
    UserService userservice;
    @GetMapping("/home")
    public String getsession(HttpServletRequest request) {
        return "id->"+request.getSession().getId();
    }
    @GetMapping("/about")
    public String about(){
        return "about";
    }
    @GetMapping("/index")
    public String index(){
        return "index";
    }

    @GetMapping("/csrftoken")
        public CsrfToken gettokken(HttpServletRequest request){
            return (CsrfToken) request.getAttribute("_csrf");
        }

    @PostMapping("/addStudent")
    public String addstudent(@RequestBody Student student){
        return studentservice.addstudent(student);
    }

    @PostMapping("/adduser")
    public String adduser(@RequestBody User user){
        return userservice.addUser(user);
    }

}
