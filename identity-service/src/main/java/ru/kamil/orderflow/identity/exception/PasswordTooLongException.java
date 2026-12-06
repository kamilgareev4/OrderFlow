package ru.kamil.orderflow.identity.exception;

public class PasswordTooLongException extends RuntimeException{

    public PasswordTooLongException(String message) {
        super(message);
    }
}
