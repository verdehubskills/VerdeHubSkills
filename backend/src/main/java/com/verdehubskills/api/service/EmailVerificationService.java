package com.verdehubskills.api.service;

import com.verdehubskills.api.exception.EmailCodeRateLimitException;
import com.verdehubskills.api.model.EmailVerificationCode;
import com.verdehubskills.api.repository.EmailVerificationCodeRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Locale;
import java.util.Objects;

@Service
public class EmailVerificationService {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int MAX_TENTATIVAS = 5;
    private static final long INTERVALO_REENVIO_SEGUNDOS = 60;
    private static final long MAX_CODIGOS_POR_HORA = 5;

    private final EmailVerificationCodeRepository repository;
    private final PasswordEncoder passwordEncoder;
    private final EmailSender emailSender;

    public EmailVerificationService(EmailVerificationCodeRepository repository,
                                    PasswordEncoder passwordEncoder,
                                    EmailSender emailSender) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
        this.emailSender = emailSender;
    }

    @Transactional
    public void enviarCodigo(String email, Integer userId, EmailCodePurpose finalidade) {
        String destinatario = email.trim().toLowerCase(Locale.ROOT);
        OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);

        repository.findTopByRecipientEmailIgnoreCaseAndPurposeOrderByCreatedAtDesc(destinatario, finalidade.name())
                .filter(ultimo -> ultimo.getCreatedAt().isAfter(agora.minusSeconds(INTERVALO_REENVIO_SEGUNDOS)))
                .ifPresent(ultimo -> {
                    throw new EmailCodeRateLimitException("Aguarde 60 segundos antes de solicitar outro código.");
                });
        if (repository.countByRecipientEmailIgnoreCaseAndCreatedAtAfter(destinatario, agora.minusHours(1))
                >= MAX_CODIGOS_POR_HORA) {
            throw new EmailCodeRateLimitException("Limite de códigos por e-mail atingido. Tente novamente mais tarde.");
        }

        repository.findByRecipientEmailIgnoreCaseAndPurposeAndConsumedAtIsNull(destinatario, finalidade.name())
                .forEach(codigoAnterior -> codigoAnterior.setConsumedAt(agora));
        repository.flush();

        String codigo = String.format(Locale.ROOT, "%06d", RANDOM.nextInt(1_000_000));
        EmailVerificationCode registro = new EmailVerificationCode();
        registro.setRecipientEmail(destinatario);
        registro.setUserId(userId);
        registro.setPurpose(finalidade.name());
        registro.setCodeHash(passwordEncoder.encode(codigo));
        registro.setCreatedAt(agora);
        registro.setExpiresAt(agora.plusMinutes(10));
        registro.setAttempts(0);
        repository.save(registro);

        emailSender.enviarCodigo(destinatario, codigo, finalidade);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean consumirCodigo(String email, Integer userId, EmailCodePurpose finalidade, String codigo) {
        String destinatario = email.trim().toLowerCase(Locale.ROOT);
        OffsetDateTime agora = OffsetDateTime.now(ZoneOffset.UTC);
        EmailVerificationCode registro = repository
                .findTopByRecipientEmailIgnoreCaseAndPurposeOrderByCreatedAtDesc(destinatario, finalidade.name())
                .orElse(null);
        if (registro == null
                || !Objects.equals(registro.getUserId(), userId)
                || registro.getConsumedAt() != null
                || !registro.getExpiresAt().isAfter(agora)
                || registro.getAttempts() >= MAX_TENTATIVAS) {
            return false;
        }

        if (!passwordEncoder.matches(codigo, registro.getCodeHash())) {
            int tentativas = registro.getAttempts() + 1;
            registro.setAttempts(tentativas);
            if (tentativas >= MAX_TENTATIVAS) {
                registro.setConsumedAt(agora);
            }
            repository.save(registro);
            return false;
        }

        registro.setConsumedAt(agora);
        repository.save(registro);
        return true;
    }

    @Scheduled(fixedDelay = 3_600_000L)
    @Transactional
    public void removerCodigosExpirados() {
        repository.deleteByExpiresAtBefore(OffsetDateTime.now(ZoneOffset.UTC));
    }
}
