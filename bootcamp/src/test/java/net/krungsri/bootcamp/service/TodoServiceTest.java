package net.krungsri.bootcamp.service;

import net.krungsri.bootcamp.model.client.TodoClientResponse;
import net.krungsri.bootcamp.model.dto.TodoRequest;
import net.krungsri.bootcamp.model.dto.TodoResponse;
import net.krungsri.bootcamp.model.GetTodosResponse;
import net.krungsri.bootcamp.entity.TodoEntity;
import net.krungsri.bootcamp.repository.TodoRepository;
import net.krungsri.bootcamp.service.client.JsonPlaceholderClient;
import net.krungsri.common.spring.boot.model.BusinessProcessingException;
import net.krungsri.common.spring.boot.model.InputValidationException;
import net.krungsri.common.spring.boot.model.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;




@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    private JsonPlaceholderClient jsonPlaceholderClient;

    @Mock
    private TodoRepository todoRepository;

    @InjectMocks
    private TodoService todoService;

    private TodoRequest todoRequest;
    private TodoEntity todoEntity;

    @BeforeEach
    void setUp() {
        todoRequest = new TodoRequest(1L, "Test Todo", false);
        todoEntity = new TodoEntity(1L, "Test Todo", false);
        todoEntity.setId(1L);
    }

    // Test saveTodo - Success Case
    @Test
    void saveTodo_WithValidRequest_ShouldReturnTodoResponse() {
        when(todoRepository.save(any(TodoEntity.class))).thenReturn(todoEntity);

        TodoResponse response = todoService.saveTodo(todoRequest);

        assertNotNull(response);
        assertEquals(1L, response.getUserId());
        assertEquals("Test Todo", response.getTitle());
        assertEquals(false, response.getCompleted());
        verify(todoRepository, times(1)).save(any(TodoEntity.class));
    }

    // Test saveTodo - Title is null
    @Test
    void saveTodo_WithNullTitle_ShouldThrowInputValidationException() {
        TodoRequest invalidRequest = new TodoRequest(1L, null, false);

        InputValidationException exception = assertThrows(
                InputValidationException.class,
                () -> todoService.saveTodo(invalidRequest)
        );

        assertEquals("I001", exception.getCode());
        assertEquals("Invalid title", exception.getMessage());
        verify(todoRepository, never()).save(any());
    }

    // Test saveTodo - Title is blank
    @Test
    void saveTodo_WithBlankTitle_ShouldThrowInputValidationException() {
        TodoRequest invalidRequest = new TodoRequest(1L, "   ", false);

        InputValidationException exception = assertThrows(
                InputValidationException.class,
                () -> todoService.saveTodo(invalidRequest)
        );

        assertEquals("I001", exception.getCode());
        verify(todoRepository, never()).save(any());
    }

    // Test saveTodo - UserId is null
    @Test
    void saveTodo_WithNullUserId_ShouldThrowInputValidationException() {
        TodoRequest invalidRequest = new TodoRequest(null, "Test", false);

        InputValidationException exception = assertThrows(
                InputValidationException.class,
                () -> todoService.saveTodo(invalidRequest)
        );

        assertEquals("I002", exception.getCode());
        assertEquals("Invalid user ID", exception.getMessage());
        verify(todoRepository, never()).save(any());
    }

    // Test saveTodo - Completed is null
    @Test
    void saveTodo_WithNullCompleted_ShouldThrowInputValidationException() {
        TodoRequest invalidRequest = new TodoRequest(1L, "Test", null);

        InputValidationException exception = assertThrows(
                InputValidationException.class,
                () -> todoService.saveTodo(invalidRequest)
        );

        assertEquals("I003", exception.getCode());
        assertEquals("Invalid completed status", exception.getMessage());
        verify(todoRepository, never()).save(any());
    }

    // Test getTodoById - Success
    @Test
    void getTodoById_WithExistingId_ShouldReturnTodoResponse() {
        when(todoRepository.findById(1L)).thenReturn(Optional.of(todoEntity));

        TodoResponse response = todoService.getTodoById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("Test Todo", response.getTitle());
        verify(todoRepository, times(1)).findById(1L);
    }

    // Test getTodoById - Not Found
    @Test
    void getTodoById_WithNonExistingId_ShouldThrowResourceNotFoundException() {
        when(todoRepository.findById(999L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> todoService.getTodoById(999L)
        );

        assertEquals("DB404", exception.getCode());
        assertEquals("Todo not found", exception.getMessage());
        verify(todoRepository, times(1)).findById(999L);
    }

    // Test getAllTodos
    @Test
    void getAllTodos_ShouldReturnListOfTodoResponses() {
        TodoEntity entity2 = new TodoEntity(2L, "Test Todo 2", true);
        entity2.setId(2L);

        when(todoRepository.findAll()).thenReturn(Arrays.asList(todoEntity, entity2));

        List<TodoResponse> responses = todoService.getAllTodos();

        assertEquals(2, responses.size());
        assertEquals("Test Todo", responses.get(0).getTitle());
        assertEquals("Test Todo 2", responses.get(1).getTitle());
        verify(todoRepository, times(1)).findAll();
    }

    // Test updateTodo - Success
    @Test
    void updateTodo_WithValidRequest_ShouldReturnUpdatedTodoResponse() {
        TodoRequest updateRequest = new TodoRequest(1L, "Updated Todo", false);
        TodoEntity updatedEntity = new TodoEntity(1L, "Updated Todo", false);
        updatedEntity.setId(1L);

        when(todoRepository.findById(1L)).thenReturn(Optional.of(todoEntity));
        when(todoRepository.save(any(TodoEntity.class))).thenReturn(updatedEntity);

        TodoResponse response = todoService.updateTodo(1L, updateRequest);

        assertEquals("Updated Todo", response.getTitle());
        verify(todoRepository, times(1)).findById(1L);
        verify(todoRepository, times(1)).save(any(TodoEntity.class));
    }

    // Test updateTodo - Already Completed
    @Test
    void updateTodo_WithCompletedTodo_ShouldThrowBusinessProcessingException() {
        TodoEntity completedEntity = new TodoEntity(1L, "Completed Todo", true);
        completedEntity.setId(1L);
        TodoRequest updateRequest = new TodoRequest(1L, "Updated", false);

        when(todoRepository.findById(1L)).thenReturn(Optional.of(completedEntity));

        BusinessProcessingException exception = assertThrows(
                BusinessProcessingException.class,
                () -> todoService.updateTodo(1L, updateRequest)
        );

        assertEquals("B500", exception.getCode());
        assertEquals("Todo already completed", exception.getMessage());
        verify(todoRepository, times(1)).findById(1L);
        verify(todoRepository, never()).save(any());
    }

    // Test deleteTodo - Success
    @Test
    void deleteTodo_WithExistingId_ShouldDeleteSuccessfully() {
        when(todoRepository.existsById(1L)).thenReturn(true);
        doNothing().when(todoRepository).deleteById(1L);

        assertDoesNotThrow(() -> todoService.deleteTodo(1L));

        verify(todoRepository, times(1)).existsById(1L);
        verify(todoRepository, times(1)).deleteById(1L);
    }

    // Test deleteTodo - Not Found
    @Test
    void deleteTodo_WithNonExistingId_ShouldThrowResourceNotFoundException() {
        when(todoRepository.existsById(999L)).thenReturn(false);

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> todoService.deleteTodo(999L)
        );

        assertEquals("DB404", exception.getCode());
        verify(todoRepository, times(1)).existsById(999L);
        verify(todoRepository, never()).deleteById(anyLong());
    }

    // Test getTodos - Success
    @Test
    void getTodos_ShouldReturnGetTodosResponse() {
        List<TodoClientResponse> mockTodos = Arrays.asList(
                new TodoClientResponse(1, 1, "External Todo 1", false),
                new TodoClientResponse(1, 2, "External Todo 2", true)
        );

        when(jsonPlaceholderClient.getTodos()).thenReturn(mockTodos);

        GetTodosResponse response = todoService.getTodosFromExternal();

        assertNotNull(response);
        assertNotNull(response.todos());
        assertEquals(2, response.todos().size());
        assertEquals(1, response.todos().getFirst().todoId());
        assertEquals("External Todo 1", response.todos().getFirst().todoTitle());
        assertFalse(response.todos().getFirst().isCompleted());
        verify(jsonPlaceholderClient, times(1)).getTodos();
    }

    // Test getTodos - Empty Response
    @Test
    void getTodos_WithEmptyResponse_ShouldReturnEmptyList() {
        when(jsonPlaceholderClient.getTodos()).thenReturn(List.of());

        GetTodosResponse response = todoService.getTodosFromExternal();

        assertNotNull(response);
        assertTrue(response.todos().isEmpty());
        verify(jsonPlaceholderClient, times(1)).getTodos();
    }
}
