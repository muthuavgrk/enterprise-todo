package com.enterprise.todo.exception;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.OptimisticLockingFailureException;
@RestControllerAdvice
public class GlobalExceptionHandler {
 @ExceptionHandler(TodoNotFoundException.class) ResponseEntity<ProblemDetail> notFound(TodoNotFoundException ex){ProblemDetail p=ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND,ex.getMessage());return ResponseEntity.status(404).body(p);}
 @ExceptionHandler(MethodArgumentNotValidException.class) ResponseEntity<ProblemDetail> invalid(MethodArgumentNotValidException ex){ProblemDetail p=ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,"Invalid todo request");p.setProperty("errors",ex.getBindingResult().getFieldErrors().stream().map(e->e.getField()+": "+e.getDefaultMessage()).toList());return ResponseEntity.badRequest().body(p);}
 @ExceptionHandler(OptimisticLockingFailureException.class) ResponseEntity<ProblemDetail> conflict(OptimisticLockingFailureException ex){return ResponseEntity.status(409).body(ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,"Concurrent update conflict"));}
}
