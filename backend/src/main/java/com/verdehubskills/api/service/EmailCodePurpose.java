package com.verdehubskills.api.service;

public enum EmailCodePurpose {
    REGISTRATION("confirmar seu e-mail"),
    PASSWORD_CHANGE("alterar sua senha"),
    ACCOUNT_DELETION("confirmar a exclusão da sua conta");

    private final String description;

    EmailCodePurpose(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
