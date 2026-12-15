package com.verdehubskills.api.service;

import com.verdehubskills.api.exception.EmailCodeRateLimitException;
import com.verdehubskills.api.model.EmailVerificationCode;
import com.verdehubskills.api.repository.EmailVerificationCodeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmailVerificationServiceTest {

    @Mock
    private EmailVerificationCodeRepository repository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailSender emailSender;

    private EmailVerificationService service;

    @BeforeEach
    void setUp() {
        service = new EmailVerificationService(repository, passwordEncoder, emailSender);
    }

    @Test
    void sendsSixDigitCodeAndPersistsOnlyItsHash() {
        when(repository.findTopByRecipientEmailIgnoreCaseAndPurposeOrderByCreatedAtDesc(
                anyString(), anyString())).thenReturn(Optional.empty());
        when(repository.findByRecipientEmailIgnoreCaseAndPurposeAndConsumedAtIsNull(
                anyString(), anyString())).thenReturn(List.of());
        when(repository.countByRecipientEmailIgnoreCaseAndCreatedAtAfter(anyString(), any()))
                .thenReturn(0L);
        when(passwordEncoder.encode(anyString())).thenReturn("bcrypt-hash");

        service.enviarCodigo(" Person@Example.com ", null, EmailCodePurpose.REGISTRATION);

        ArgumentCaptor<EmailVerificationCode> registro = ArgumentCaptor.forClass(EmailVerificationCode.class);
        verify(repository).save(registro.capture());
        ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
        verify(emailSender).enviarCodigo(eq("person@example.com"), codigo.capture(), eq(EmailCodePurpose.REGISTRATION));
        assertTrue(codigo.getValue().matches("\\d{6}"));
        verify(passwordEncoder).encode(codigo.getValue());
        assertEquals("bcrypt-hash", registro.getValue().getCodeHash());
        assertEquals("person@example.com", registro.getValue().getRecipientEmail());
        assertEquals(registro.getValue().getCreatedAt().plusMinutes(10), registro.getValue().getExpiresAt());
    }

    @Test
    void consumesValidCodeOnceForTheMatchingUserAndPurpose() {
        EmailVerificationCode registro = registroValido();
        when(repository.findTopByRecipientEmailIgnoreCaseAndPurposeOrderByCreatedAtDesc(
                "person@example.com", EmailCodePurpose.PASSWORD_CHANGE.name()))
                .thenReturn(Optional.of(registro));
        when(passwordEncoder.matches("123456", "bcrypt-hash")).thenReturn(true);

        assertTrue(service.consumirCodigo(
                "person@example.com", 12, EmailCodePurpose.PASSWORD_CHANGE, "123456"));
        assertNotNull(registro.getConsumedAt());
        verify(repository).save(registro);
    }

    @Test
    void fifthIncorrectAttemptConsumesCode() {
        EmailVerificationCode registro = registroValido();
        registro.setAttempts(4);
        when(repository.findTopByRecipientEmailIgnoreCaseAndPurposeOrderByCreatedAtDesc(
                "person@example.com", EmailCodePurpose.PASSWORD_CHANGE.name()))
                .thenReturn(Optional.of(registro));
        when(passwordEncoder.matches("000000", "bcrypt-hash")).thenReturn(false);

        assertFalse(service.consumirCodigo(
                "person@example.com", 12, EmailCodePurpose.PASSWORD_CHANGE, "000000"));
        assertEquals(5, registro.getAttempts());
        assertNotNull(registro.getConsumedAt());
        verify(repository).save(registro);
    }

    @Test
    void rejectsResendWithinTheCooldown() {
        EmailVerificationCode ultimo = registroValido();
        ultimo.setPurpose(EmailCodePurpose.REGISTRATION.name());
        ultimo.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC).minusSeconds(10));
        when(repository.findTopByRecipientEmailIgnoreCaseAndPurposeOrderByCreatedAtDesc(
                "person@example.com", EmailCodePurpose.REGISTRATION.name()))
                .thenReturn(Optional.of(ultimo));

        assertThrows(EmailCodeRateLimitException.class,
                () -> service.enviarCodigo("person@example.com", null, EmailCodePurpose.REGISTRATION));
        verifyNoInteractions(emailSender);
    }

    private EmailVerificationCode registroValido() {
        EmailVerificationCode registro = new EmailVerificationCode();
        registro.setRecipientEmail("person@example.com");
        registro.setUserId(12);
        registro.setPurpose(EmailCodePurpose.PASSWORD_CHANGE.name());
        registro.setCodeHash("bcrypt-hash");
        registro.setCreatedAt(OffsetDateTime.now(ZoneOffset.UTC));
        registro.setExpiresAt(OffsetDateTime.now(ZoneOffset.UTC).plusMinutes(10));
        registro.setAttempts(0);
        return registro;
    }
}
