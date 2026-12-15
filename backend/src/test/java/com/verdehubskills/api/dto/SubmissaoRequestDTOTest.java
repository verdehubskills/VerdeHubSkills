package com.verdehubskills.api.dto;

import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class SubmissaoRequestDTOTest {

    @Test
    void talentIdMayBeOmittedBecauseSubmissionUsesAuthenticatedTalent() {
        var request = new SubmissaoRequestDTO(
                null, 101, "https://example.com/entrega", "Resumo da entrega");

        try (var factory = Validation.buildDefaultValidatorFactory()) {
            assertTrue(factory.getValidator().validate(request).isEmpty());
        }
    }
}
