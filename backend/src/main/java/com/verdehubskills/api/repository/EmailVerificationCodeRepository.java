package com.verdehubskills.api.repository;

import com.verdehubskills.api.model.EmailVerificationCode;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface EmailVerificationCodeRepository extends JpaRepository<EmailVerificationCode, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<EmailVerificationCode> findTopByRecipientEmailIgnoreCaseAndPurposeOrderByCreatedAtDesc(
            String recipientEmail, String purpose);

    List<EmailVerificationCode> findByRecipientEmailIgnoreCaseAndPurposeAndConsumedAtIsNull(
            String recipientEmail, String purpose);

    long countByRecipientEmailIgnoreCaseAndCreatedAtAfter(String recipientEmail, OffsetDateTime after);

    int deleteByExpiresAtBefore(OffsetDateTime before);
}
