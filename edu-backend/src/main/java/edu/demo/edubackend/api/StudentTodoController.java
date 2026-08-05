package edu.demo.edubackend.api;

import edu.demo.edubackend.dto.StudentTodoDto;
import edu.demo.edubackend.service.StudentTodoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/todo")
@RequiredArgsConstructor
public class StudentTodoController {

    private final StudentTodoService todoService;

    @GetMapping
    public ResponseEntity<List<StudentTodoDto>> getStudentTodoList() {
        List<StudentTodoDto> todos = todoService.getTodoListForCurrentStudent();
        return ResponseEntity.ok(todos);
    }
}
