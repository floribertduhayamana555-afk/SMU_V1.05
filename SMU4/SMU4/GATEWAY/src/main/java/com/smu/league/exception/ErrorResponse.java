package com.smu.league.exception;

import java.io.Serializable;

public record ErrorResponse(String errorCode, String message,
                            String details) implements Serializable { }
