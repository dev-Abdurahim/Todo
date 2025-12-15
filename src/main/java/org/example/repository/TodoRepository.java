package org.example.repository;

import org.example.model.Todo;

import java.util.List;

public interface TodoRepository {
    void save(Todo todo);
    Todo findById(int id);
    List<Todo> findByUserId(int userId);
    List<Todo> findAll();
    void update(Todo todo);
    void delete(int id);

}
