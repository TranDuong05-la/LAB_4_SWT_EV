package com.example.demo.controller;


import com.example.demo.model.Student;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RestController // đánh dấu cho spring boot bt đây là lớp APi
@SecurityRequirement(name = "api")
public class StudentController {

    List<Student> students = new ArrayList<Student>();
    // 1. lấy danh sách tất cả sinh viên
    // => GET: /api/student
    @GetMapping ("/api/student")
    public ResponseEntity get() {// trả về danh sách sinh viên
        return ResponseEntity.ok(students);
    }

    // 1b. lấy ra thông tin của 1 thằng sinh viên bằng id
    //=> GET: /api/student/id

    // 2. Tạo ra 1 thằng sinh viên mới
    // => POST:( đã bao gồm hàm ý create new) /api/student
    @PostMapping ("/api/student")
    public ResponseEntity create(@Valid @RequestBody Student student) {
        students.add(student);
        return ResponseEntity.ok(students);
    }


    // 3. update thông tin của 1 thằng sing viên
    // => PUT: /api/student/id (update dựa trên 1 thk tồn tại)

    // 4. Delete thông tin 1 thk sinh viên
    //=> DELETE: /api/student/id
}
