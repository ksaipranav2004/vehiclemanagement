package com.demo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.demo.model.User;
import com.demo.util.DBConnection;

public class UserDaoImpl implements UserDao {
    private User mapUser(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("name"),
                rs.getString("username"), rs.getString("role"));
    }

    @Override
    public Credentials findByUsername(String username) throws SQLException {
        String sql = "SELECT id, name, username, role, password_hash FROM users WHERE username=?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Credentials(mapUser(rs), rs.getString("password_hash")) : null;
            }
        }
    }

    @Override
    public boolean registerUser(String name, String username, String passwordHash) throws SQLException {
        // Role is always USER. It never comes from the submitted form.
        String sql = "INSERT INTO users(name, username, password_hash, role) VALUES(?, ?, ?, 'USER')";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, username);
            ps.setString(3, passwordHash);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<User> getRegisteredUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, name, username, role FROM users WHERE role='USER' ORDER BY id DESC";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(mapUser(rs));
        }
        return users;
    }
}
