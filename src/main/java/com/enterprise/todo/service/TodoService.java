package com.enterprise.todo.service;
import com.enterprise.todo.dto.*;
import com.enterprise.todo.entity.Todo;
import com.enterprise.todo.exception.TodoNotFoundException;
import com.enterprise.todo.repository.TodoRepository;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class TodoService {
 private final TodoRepository repository;
 public TodoService(TodoRepository repository){this.repository=repository;}
 private Todo find(Long id){return repository.findById(id).orElseThrow(()->new TodoNotFoundException(id));}
 private TodoResponse response(Todo t){return new TodoResponse(t.getId(),t.getTitle(),t.getDescription(),t.isCompleted(),t.getCreatedAt(),t.getUpdatedAt(),t.getVersion());}
 @Transactional(readOnly=true) public Page<TodoResponse> list(Pageable pageable){return repository.findAll(pageable).map(this::response);}
 @Transactional(readOnly=true) public TodoResponse get(Long id){return response(find(id));}
 @Transactional public TodoResponse create(TodoRequest request){Todo t=new Todo();assign(t,request);return response(repository.saveAndFlush(t));}
 private void assign(Todo t,TodoRequest r){t.setTitle(r.title());t.setDescription(r.description());t.setCompleted(r.completed());}
 @Transactional public TodoResponse update(Long id,TodoRequest request){Todo t=find(id);assign(t,request);return response(repository.saveAndFlush(t));}
 @Transactional public TodoResponse complete(Long id){Todo t=find(id);t.setCompleted(true);return response(repository.saveAndFlush(t));}
 @Transactional public void delete(Long id){Todo t=find(id);repository.delete(t);}
}
