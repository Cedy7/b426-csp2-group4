package com.joysistvi.ribbons.view;

import com.joysistvi.ribbons.model.User;
import com.joysistvi.ribbons.service.UserService;

public class LoginView {

    private static final int MAX_ATTEMPTS = 3;

    private final UserService userService;

    public LoginView(UserService userService) {
        this.userService = userService;
    }

    public User promptLogin() {
        int attempts = 0;

        while (attempts < MAX_ATTEMPTS) {
            System.out.println("\n=== LOGIN ===");
            String username = ConsoleInput.readString("Enter username: ");
            String password = ConsoleInput.readPassword("Enter password: ");

            User loggedIn = userService.loginUser(username, password);

            if (loggedIn != null) {
                return loggedIn;
            }

            attempts++;
            System.out.println("Login failed: Invalid username or password. (" + attempts + "/" + MAX_ATTEMPTS + ")");
        }

        System.out.println("\nToo many failed attempts. The program will now close.");
        return null;
    }
}