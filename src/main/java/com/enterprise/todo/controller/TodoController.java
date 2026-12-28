package com.enterprise.todo.controller;
import com.enterprise.todo.dto.*;
import com.enterprise.todo.service.TodoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.net.URI;
@RestController @RequestMapping("/api/todos")
public class TodoController {
 private final TodoService service;
 public TodoController(TodoService service){this.service=service;}
 @GetMapping public Page<TodoResponse> list(@PageableDefault(size=20,sort="id") Pageable pageable){return service.list(pageable);}
 @GetMapping("/{id}") public TodoResponse get(@PathVariable Long id){return service.get(id);}
 @PostMapping public ResponseEntity<TodoResponse> create(@Valid @RequestBody TodoRequest request){TodoResponse todo=service.create(request);return ResponseEntity.created(URI.create("/api/todos/"+todo.id())).body(todo);}
 @PutMapping("/{id}") public TodoResponse update(@PathVariable Long id,@Valid @RequestBody TodoRequest request){return service.update(id,request);}
 @PatchMapping("/{id}/complete") public TodoResponse complete(@PathVariable Long id){return service.complete(id);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id){service.delete(id);}
}
