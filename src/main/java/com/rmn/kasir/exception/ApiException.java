package com.rmn.kasir.exception;

import org.springframework.http.HttpStatus;

// Exception khusus untuk error yang status HTTP dan pesannya sudah ditentukan.
public class ApiException extends RuntimeException {

    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
