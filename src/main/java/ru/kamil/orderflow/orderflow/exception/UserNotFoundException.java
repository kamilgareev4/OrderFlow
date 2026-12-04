package ru.kamil.orderflow.orderflow.exception;

public class UserNotFoundException extends RuntimeException{

    public UserNotFoundException(String username) {
        super("User '" + username + "' not found");
    }
}
