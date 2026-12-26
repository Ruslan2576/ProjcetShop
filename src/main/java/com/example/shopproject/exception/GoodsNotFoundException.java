package com.example.shopproject.exception;

public class GoodsNotFoundException extends RuntimeException{
    public GoodsNotFoundException() {
        super("Товар не найден");
    }
}
