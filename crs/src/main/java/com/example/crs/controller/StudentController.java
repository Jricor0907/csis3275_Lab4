package com.example.crs.controller;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.crs.model.Student;
import com.example.crs.model.StudentLoginRequest;

@CrossOrigin(origins = {
    "http://localhost:5173",
    "http://localhost:8081"
})
@RestController
@RequestMapping("/api")
public class StudentController {

    private static final Map<String, Student> students =
            new ConcurrentHashMap<>();

    static {
        Student defaultStudent = new Student(
                "1001",
                "123456",
                "Test Student",
                "student@example.com"
        );

        students.put(defaultStudent.getStudentId(), defaultStudent);
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @RequestBody Student student) {

        if (student == null
                || isBlank(student.getStudentId())
                || isBlank(student.getPassword())
                || isBlank(student.getName())
                || isBlank(student.getEmail())) {

            return ResponseEntity
                    .badRequest()
                    .body("All fields are required.");
        }

        Student existingStudent = students.putIfAbsent(
                student.getStudentId(), student);

        if (existingStudent != null) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body("Student ID already exists.");
        }

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Student registered successfully.");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(
            @RequestBody StudentLoginRequest loginRequest) {

        String password = loginRequest.getPassword();
        String userId = loginRequest.getUserId();
        String role = loginRequest.getRole();

        Map<String, Object> response = new HashMap<>();

        // Faculty Login
        if ("FACULTY".equals(role)) {

            if ("faculty1".equals(userId)
                    && "123".equals(password)) {

                response.put("status", "success");
                response.put("userId", userId);
                response.put("role", "FACULTY");

                return ResponseEntity.ok(response);
            } else {

                response.put("status", "error");
                response.put("message",
                        "Invalid Faculty credentials.");

                return ResponseEntity
                        .status(HttpStatus.UNAUTHORIZED)
                        .body(response);
            }
        }

        // Student Login
        if ("STUDENT".equals(role)) {

            if (isBlank(userId) || isBlank(password)) {

                response.put("status", "error");
                response.put("message",
                        "Student ID and password are required.");

                return ResponseEntity.badRequest().body(response);
            }

            Student student = students.get(userId);

            if (student != null
                    && student.getPassword().equals(password)) {

                response.put("status", "success");
                response.put("userId", userId);
                response.put("role", "STUDENT");

                return ResponseEntity.ok(response);
            }

            response.put("status", "error");
            response.put("message",
                    "Invalid Student ID or password.");

            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(response);
        }

        response.put("status", "error");
        response.put("message", "Invalid role.");

        return ResponseEntity.badRequest().body(response);
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}