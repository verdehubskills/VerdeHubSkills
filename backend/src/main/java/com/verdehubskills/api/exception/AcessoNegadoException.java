package com.verdehubskills.api.exception;

/** Ação que o papel do usuário não permite (ex.: recrutador mexendo em vaga de outro). Vira 403. */
public class AcessoNegadoException extends RuntimeException {
    public AcessoNegadoException(String message) { super(message); }
}
