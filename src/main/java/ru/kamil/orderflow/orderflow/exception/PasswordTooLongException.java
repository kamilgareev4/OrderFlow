package ru.kamil.orderflow.orderflow.exception;

public class PasswordTooLongException extends RuntimeException{

    public PasswordTooLongException(String message) {
        super(message);
    }
}
