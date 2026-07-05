package com.example.ecommerce.exception;

// Loi nghiep vu do client gui yeu cau khong hop le (vd: mua qua ton kho, ten trung...)
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
