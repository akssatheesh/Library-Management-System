package com.library.services;

import com.library.dao.UserDAO;
import com.library.modules.User;
import java.sql.Connection;
import java.util.List;

public class UserServices {
    private final UserDAO userDAO;

    public UserServices(Connection connection) {
        this.userDAO = new UserDAO(connection); // pass the connection
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();  // Exception handled in DAO
    }

    public boolean addUser(User user) {
        return userDAO.addUser(user);  // Exception handled in DAO
    }

    public boolean updateUser(User user) {
        return userDAO.updateUser(user);  // Exception handled in DAO
    }

    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);  // Exception handled in DAO
    }

    public User getUserById(int userId) {
        return userDAO.getUserById(userId);  // Exception handled in DAO
    }

    public User login(String username, String password) {
        return userDAO.login(username, password); // Call the correct DAO method
    }
}
