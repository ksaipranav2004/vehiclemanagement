package com.demo.dao;

import java.sql.SQLException;
import java.util.List;
import com.demo.model.User;

public interface UserDao {
    record Credentials(User user, String passwordHash) {}

    Credentials findByUsername(String username) throws SQLException;
    boolean registerUser(String name, String username, String passwordHash) throws SQLException;
    List<User> getRegisteredUsers() throws SQLException;
}
