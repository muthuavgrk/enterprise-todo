package com.enterprise.todo.service;
import com.enterprise.todo.dto.TodoRequest;
import com.enterprise.todo.entity.Todo;
import com.enterprise.todo.repository.TodoRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class TodoServiceTest {
 @Test void getMissingTodoThrows(){TodoRepository repo=mock(TodoRepository.class);when(repo.findById(99L)).thenReturn(Optional.empty());assertThrows(com.enterprise.todo.exception.TodoNotFoundException.class,()->new TodoService(repo).get(99L));}
 @Test void completeTodo(){TodoRepository repo=mock(TodoRepository.class);Todo todo=new Todo();todo.setTitle("test");when(repo.findById(1L)).thenReturn(Optional.of(todo));when(repo.saveAndFlush(todo)).thenReturn(todo);assertTrue(new TodoService(repo).complete(1L).completed());verify(repo).saveAndFlush(todo);}
}
