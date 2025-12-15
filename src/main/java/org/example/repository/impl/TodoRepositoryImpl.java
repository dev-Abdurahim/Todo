package org.example.repository.impl;

import org.example.mapper.TodoRowMapper;
import org.example.model.Todo;
import org.example.repository.TodoRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TodoRepositoryImpl implements TodoRepository {

    private final JdbcTemplate jdbcTemplate;

    public TodoRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public void save(Todo todo) {
        String sql = "insert into todos (title, description, image_path, user_id, completed) values" +
                "(?,?,?,?,?)";
        jdbcTemplate.update(sql, todo.getTitle(),
                todo.getDescription(),
                todo.getImage_path(),
                todo.getUser_id(),
                todo.isCompleted());
    }

    @Override
    public Todo findById(int id) {
        String sql = "select * from todos where id = ?";
        try {
            return jdbcTemplate.queryForObject(sql, new TodoRowMapper(), id);
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public List<Todo> findByUserId(int userId) {
       String sql = "select * from todos where user_id = ?";
       return jdbcTemplate.query(sql,new TodoRowMapper(), userId);
    }

    @Override
    public List<Todo> findAll() {
       String sql = "select * from todos";
       return jdbcTemplate.query(sql,new TodoRowMapper());
    }

    @Override
    public void update(Todo todo) {
        String sql = "update todos set title = ?, description = ?, " +
                "image_path = ?, user_id = ?, completed = ? where id = ?";
        jdbcTemplate.update(sql, todo.getTitle(),
                todo.getDescription(),
                todo.getImage_path(),
                todo.getUser_id(),
                todo.isCompleted(),
                todo.getId());
    }

    @Override
    public void delete(int id) {
        String sql = "delete from todos where id = ?";
        jdbcTemplate.update(sql,id);
    }
}
