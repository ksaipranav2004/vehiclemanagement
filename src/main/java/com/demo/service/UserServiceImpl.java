package com.demo.service;

import java.sql.SQLException;
import java.util.List;
import java.util.Locale;

import com.demo.dao.UserDao;
import com.demo.dao.UserDaoImpl;
import com.demo.exceptions.AccountException;
import com.demo.model.User;
import com.demo.util.PasswordUtil;

public class UserServiceImpl implements UserService {
    private final UserDao dao;

    public UserServiceImpl() { this(new UserDaoImpl()); }
    public UserServiceImpl(UserDao dao) { this.dao = dao; }

    private String clean(String value) { return value == null ? "" : value.trim(); }

    @Override
    public User login(String username, String password) throws AccountException {
        username = clean(username).toLowerCase(Locale.ROOT);
        if (!username.matches("[a-z0-9_]{3,30}") || password == null
                || password.isEmpty() || password.length() > 128) {
            throw new AccountException("Invalid username or password.");
        }
        try {
            UserDao.Credentials credentials = dao.findByUsername(username);
            if (credentials == null || !PasswordUtil.verify(password, credentials.passwordHash())) {
                throw new AccountException("Invalid username or password.");
            }
            User user = credentials.user();
            if (!List.of("ADMIN", "USER").contains(user.getRole())) {
                throw new AccountException("Invalid username or password.");
            }
            return user;
        } catch (SQLException e) {
            throw new AccountException("Unable to sign in. Check your database setup.", e);
        }
    }

    @Override
    public void register(String name, String username, String password, String confirmPassword)
            throws AccountException {
        name = clean(name);
        username = clean(username).toLowerCase(Locale.ROOT);
        if (name.isEmpty() || name.length() > 80) {
            throw new AccountException("Enter a name of 1 to 80 characters.");
        }
        if (!username.matches("[a-z0-9_]{3,30}")) {
            throw new AccountException("Username must be 3–30 letters, numbers or underscores.");
        }
        if (password == null || password.length() < 8 || password.length() > 128) {
            throw new AccountException("Password must contain 8–128 characters.");
        }
        if (!password.equals(confirmPassword)) {
            throw new AccountException("Passwords do not match.");
        }
        try {
            if (!dao.registerUser(name, username, PasswordUtil.hash(password))) {
                throw new AccountException("Unable to create your account.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) throw new AccountException("This username is already taken.");
            throw new AccountException("Unable to create your account. Check your database setup.", e);
        }
    }

    @Override
    public List<User> getRegisteredUsers() throws AccountException {
        try {
            return dao.getRegisteredUsers();
        } catch (SQLException e) {
            throw new AccountException("Unable to load registered users.", e);
        }
    }
}
