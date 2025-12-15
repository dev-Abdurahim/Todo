package org.example.mapper;

import org.example.model.Todo;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class TodoRowMapper implements RowMapper<Todo> {

    @Override
    public Todo mapRow(ResultSet rs, int rowNum) throws SQLException {
        Todo todo = new Todo();
        todo.setId(rs.getInt("id"));
        todo.setTitle(rs.getString("title"));
        todo.setDescription(rs.getString("description"));
        todo.setImage_path(rs.getString("image_path"));
        todo.setUser_id(rs.getInt("user_id"));
        todo.setCompleted(rs.getBoolean("completed"));
        return todo;

    }
}
