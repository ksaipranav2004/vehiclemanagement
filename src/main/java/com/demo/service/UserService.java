package com.demo.service;

import java.util.List;
import com.demo.exceptions.AccountException;
import com.demo.model.User;

public interface UserService {
    User login(String username, String password) throws AccountException;
    void register(String name, String username, String password, String confirmPassword) throws AccountException;
    List<User> getRegisteredUsers() throws AccountException;
}
