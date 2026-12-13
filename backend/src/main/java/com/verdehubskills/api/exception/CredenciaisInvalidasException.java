package com.verdehubskills.api.exception;

/** Credencial inválida, conta inativa ou pendente. Vira 401. */
public class CredenciaisInvalidasException extends RuntimeException {
    public CredenciaisInvalidasException(String message) { super(message); }
}
