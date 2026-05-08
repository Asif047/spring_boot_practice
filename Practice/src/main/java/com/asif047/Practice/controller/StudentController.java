package com.asif047.Practice.controller;

import com.asif047.Practice.dto.AddStudentRequestDto;
import com.asif047.Practice.dto.StudentDto;
import com.asif047.Practice.service.StudentService;
import com.asif047.Practice.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentDto>>> getAllStudents() {
        List<StudentDto> students = studentService.getAllStudents();
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully", students));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDto>> getStudentById(@PathVariable Long id) {
        StudentDto studentDto = studentService.getStudentById(id);
        return ResponseEntity.ok(ApiResponse.success("Student fetched successfully", studentDto));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<StudentDto>> createNewStudent(@RequestBody @Valid AddStudentRequestDto addStudentRequestDto) {
        StudentDto studentDto = studentService.createNewStudent(addStudentRequestDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Student created successfully", studentDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAStudent(@PathVariable Long id) {
        studentService.deleteStudentById(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully", null));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDto>> updateStudent(@PathVariable Long id,
                                                    @RequestBody AddStudentRequestDto addStudentRequestDto) {
        StudentDto studentDto = studentService.updateStudent(id, addStudentRequestDto);
        return ResponseEntity.ok(ApiResponse.success("Student updated successfully", studentDto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentDto>> updatePartialStudent(@PathVariable Long id,
                                                           @RequestBody Map<String, Object> updates) {
        StudentDto studentDto = studentService.updatePartialStudent(id, updates);
        return ResponseEntity.ok(ApiResponse.success("Student partially updated successfully", studentDto));
    }
}