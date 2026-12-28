package com.onclass.capability.model.technology.exception;

public class TechnologiesUnavailableException extends RuntimeException {

    public TechnologiesUnavailableException(Throwable cause) {
        super("No fue posible consultar las tecnologías", cause);
    }
}
