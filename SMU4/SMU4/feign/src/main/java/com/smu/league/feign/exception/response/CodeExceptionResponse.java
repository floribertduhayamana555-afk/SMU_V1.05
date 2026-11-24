package com.smu.league.feign.exception.response;

public class CodeExceptionResponse extends RuntimeException {
    public CodeExceptionResponse(String message) {
        super(message);
    }
}
