package org.example.repository;

import org.example.model.User;

import java.util.List;

public interface UserRepository {
    void save(User user);
    User findByUsername(String username);
    User findById(int id);
    List<User> findAll();
}
