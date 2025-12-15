package org.example.service;

import org.example.model.Todo;
import org.example.model.User;
import org.example.repository.TodoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.logging.Filter;

@Service
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserService userService;

    @Value("${uploads.path}")
    private String uploadsPath;

    @Autowired
    public TodoService(TodoRepository todoRepository, UserService userService) {
        this.todoRepository = todoRepository;
        this.userService = userService;
    }

    public void createTodo(Todo todo, MultipartFile image) throws IOException {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        todo.setUser_id(currentUser.getId());
        if (image != null && !image.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path filePath = Paths.get(uploadsPath, fileName);
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, image.getBytes());
            todo.setImage_path(fileName);
        }
        todoRepository.save(todo);

    }
    // --- Hozirgi foydalanuvchi uchun Todo ro‘yxatini olish ---

    public List<Todo> getTodosForCurrentUser() throws AccessDeniedException {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        if (currentUser.getRole().equals("ROLE_ADMIN")) {
            return todoRepository.findAll();
        }
        return todoRepository.findByUserId(currentUser.getId());

    }

    public List<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    public Todo findById(int id) {
        return todoRepository.findById(id);
    }

    public void updateTodo(int id, Todo updateTodo, MultipartFile image) throws IOException {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        Todo existingTodo = todoRepository.findById(id);
        if (existingTodo == null) {
            throw new IllegalArgumentException("Todo not found");
        }
        if (!currentUser.getRole().equals("ROLE_ADMIN") && existingTodo.getUser_id()!= currentUser.getId()) {
            throw new AccessDeniedException("Access denied to update this todo");
        }
        existingTodo.setTitle(updateTodo.getTitle());
        existingTodo.setDescription(updateTodo.getDescription());
        existingTodo.setCompleted(updateTodo.isCompleted());
        if (image != null && !image.isEmpty()) {
            if (existingTodo.getImage_path() != null) {
                Files.deleteIfExists(Paths.get(uploadsPath, existingTodo.getImage_path()));
            }
            String fileName = UUID.randomUUID() + "_" + image.getOriginalFilename();
            Path filePath = Paths.get(uploadsPath, fileName);
            Files.write(filePath, image.getBytes());
            existingTodo.setImage_path(fileName);
        }
        todoRepository.update(existingTodo);
    }

    public void deleteTodo(int id) throws AccessDeniedException {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        Todo todo = todoRepository.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("Todo not found");
        }
        if (!currentUser.getRole().equals("ROLE_ADMIN") && todo.getUser_id() != currentUser.getId()) {
            throw new AccessDeniedException("Access denied to delete this todo");
        }
        if (todo.getImage_path() != null) {
            try {
                Files.deleteIfExists(Paths.get(uploadsPath, todo.getImage_path()));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        todoRepository.delete(id);
    }

    public void toggleCompleted(int id) throws AccessDeniedException {
        User currentUser = userService.getCurrentUser();
        if (currentUser == null) {
            throw new AccessDeniedException("User not authenticated");
        }
        Todo todo = todoRepository.findById(id);
        if (todo == null) {
            throw new IllegalArgumentException("Todo not found");
        }
        if (!currentUser.getRole().equals("ROLE_ADMIN") && todo.getUser_id() != currentUser.getId()) {
            throw new AccessDeniedException("Access denied to toggle this todo");
        }
        todo.setCompleted(!todo.isCompleted());
        todoRepository.update(todo);
    }

    public Resource downloadImage(int id) throws MalformedURLException {
        Todo todo = todoRepository.findById(id);
        if (todo == null || todo.getImage_path() == null) {
            throw new IllegalArgumentException("Image not found");
        }
        Path filePath = Paths.get(uploadsPath, todo.getImage_path());
        Resource resource = new UrlResource(filePath.toUri());
        if(!resource.exists() || !resource.isReadable()){
            throw new IllegalArgumentException("Image file not found or not readable");
        }
       return resource;
    }
}
