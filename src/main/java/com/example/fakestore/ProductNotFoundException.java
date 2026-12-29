package com.example.fakestore;

public class ProductNotFoundException extends RuntimeException {
    public ProductNotFoundException(Long id) { super("Product not found: " + id); }
}

class UpstreamFailure extends RuntimeException {
    UpstreamFailure(String message) { super(message); }
    UpstreamFailure(String message, Throwable cause) { super(message, cause); }
}
