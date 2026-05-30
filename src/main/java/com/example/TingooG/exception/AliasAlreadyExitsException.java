package com.example.TingooG.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class AliasAlreadyExitsException extends RuntimeException {
    public AliasAlreadyExitsException(String message) {
        super(message);
    }
}
