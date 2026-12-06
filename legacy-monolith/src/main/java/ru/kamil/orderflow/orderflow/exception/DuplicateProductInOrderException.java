package ru.kamil.orderflow.orderflow.exception;

public class DuplicateProductInOrderException extends RuntimeException{

    public DuplicateProductInOrderException(Long productId) {
        super("Product " + productId + " appears more than once in the order");
    }
}
