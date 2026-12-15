package com.verdehubskills.api.service;

public interface EmailSender {
    void enviarCodigo(String destinatario, String codigo, EmailCodePurpose finalidade);
}
