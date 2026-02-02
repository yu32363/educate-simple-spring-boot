package net.krungsri.bootcamp.service;

import net.krungsri.bootcamp.model.GetTodosResponse;
import net.krungsri.bootcamp.model.Todo;
import net.krungsri.bootcamp.model.client.TodoClientResponse;
import net.krungsri.bootcamp.model.dto.TodoRequest;
import net.krungsri.bootcamp.model.dto.TodoResponse;
import net.krungsri.bootcamp.entity.TodoEntity;
import net.krungsri.bootcamp.repository.TodoRepository;
import net.krungsri.bootcamp.service.client.JsonPlaceholderClient;
import net.krungsri.common.spring.boot.model.BusinessProcessingException;
import net.krungsri.common.spring.boot.model.InputValidationException;
import net.krungsri.common.spring.boot.model.ResourceNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TodoService {

    @Autowired
    TodoRepository todoRepository;

    @Autowired
    private JsonPlaceholderClient jsonPlaceholderClient;

    public TodoResponse saveTodo(TodoRequest request){
        if (request.getTitle() == null || request.getTitle().isBlank()) {
            throw new InputValidationException("I001", "Invalid title", "Title cannot be null or empty");
        }
        if (request.getUserId() == null) {
            throw new InputValidationException("I002", "Invalid user ID", "User ID cannot be null");
        }
        if (request.getCompleted() == null) {
            throw new InputValidationException("I003", "Invalid completed status", "Completed status cannot be null");
        }

        TodoEntity savedEntity = todoRepository.save(
                new TodoEntity(request.getUserId(), request.getTitle(), request.getCompleted())
        );

        return new TodoResponse(
                savedEntity.getUserId(),
                savedEntity.getId(),
                savedEntity.getTitle(),
                savedEntity.getCompleted()
        );
    }

    public TodoResponse getTodoById(Long id){
        TodoEntity entity = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "DB404",
                        "Todo not found",
                        "Todo with id " + id + " not found in database"
                ));

        return new TodoResponse(entity.getUserId(), entity.getId(), entity.getTitle(), entity.getCompleted());
    }

    public List<TodoResponse> getAllTodos(){
        return todoRepository.findAll().stream()
                .map(entity -> new TodoResponse(entity.getUserId(), entity.getId(), entity.getTitle(), entity.getCompleted()))
                .toList();
    }

    public TodoResponse updateTodo(Long id, TodoRequest request){
        TodoEntity entity = todoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "DB404",
                        "Todo not found",
                        "Todo with id " + id + " not found in database"
                ));

        if (entity.getCompleted() && !request.getCompleted().equals(entity.getCompleted())) {
            throw new BusinessProcessingException(
                    "B500",
                    "Todo already completed",
                    "Cannot modify completed todo with id " + id
            );
        }

        entity.setUserId(request.getUserId());
        entity.setTitle(request.getTitle());
        entity.setCompleted(request.getCompleted());

        TodoEntity updatedEntity = todoRepository.save(entity);

        return new TodoResponse(
                updatedEntity.getUserId(),
                updatedEntity.getId(),
                updatedEntity.getTitle(),
                updatedEntity.getCompleted()
        );
    }

    public void deleteTodo(Long id){
        if (!todoRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "DB404",
                    "Todo not found",
                    "Todo with id " + id + " not found in database"
            );
        }
        todoRepository.deleteById(id);
    }

    // New method to get todos from external API
    public GetTodosResponse getTodosFromExternal() {
        List<TodoClientResponse> todos = jsonPlaceholderClient.getTodos();
        return new GetTodosResponse(todos.stream()
                .map(td -> new Todo(td.id(), td.title(), td.completed()))
                .toList());
    }
}
