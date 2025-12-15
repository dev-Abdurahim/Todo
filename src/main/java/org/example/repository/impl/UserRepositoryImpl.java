package org.example.repository.impl;

import org.example.mapper.UserRowMapper;
import org.example.model.User;
import org.example.repository.UserRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final JdbcTemplate jdbcTemplate;

    public UserRepositoryImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Override
    public void save(User user) {
        String sql = "insert into users (username, password, role) values (?,?,?)";
        jdbcTemplate.update(sql,user.getUsername(),user.getPassword(),user.getRole());
    }

    @Override
    public User findByUsername(String username) {
        String sql = "select * from users where username = ?";
        try {
           return jdbcTemplate.queryForObject(sql,new UserRowMapper(),username);
        }catch (Exception e){
            return null;
        }
    }

    @Override
    public User findById(int id) {
        String sql = "select * from users where id = ?";
        try {
            return jdbcTemplate.queryForObject(sql,new UserRowMapper(),id);
        }catch (Exception e){
            return null;
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "select * from users";
        return jdbcTemplate.query(sql,new UserRowMapper());
    }
}
