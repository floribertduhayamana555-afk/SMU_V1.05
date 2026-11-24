package com.smu.league.feign.exception;

import com.smu.league.feign.core.dto.FieldsValidatorResponse;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class RemoteApiException extends RuntimeException {

    private final HttpStatus status;
    private final FieldsValidatorResponse validation;

    public RemoteApiException(HttpStatus status, String message) {
        super(message != null && !message.isEmpty() ? message : "Une erreur est survenue lors de l'appel à l'API distante");
        this.status = status;
        this.validation = null;
    }

    public RemoteApiException(HttpStatus status, FieldsValidatorResponse validation) {
        this(status, validation, "Erreur de validation de la requête");
    }

    public RemoteApiException(HttpStatus status, FieldsValidatorResponse validation, String defaultMessage) {
        super(extractValidationMessage(validation, defaultMessage));
        this.status = status;
        this.validation = validation;
    }

    private static String extractValidationMessage(FieldsValidatorResponse validation, String defaultMessage) {
        if (validation == null) return defaultMessage;
        try {
            java.lang.reflect.Method getMessage = validation.getClass().getMethod("getMessage");
            Object message = getMessage.invoke(validation);
            if (message != null) return message.toString();
        } catch (Exception ignored) {}
        return validation.toString();
    }
}
