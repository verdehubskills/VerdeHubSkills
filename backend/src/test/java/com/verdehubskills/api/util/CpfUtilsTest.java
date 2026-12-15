package com.verdehubskills.api.util;

import com.verdehubskills.api.dto.CadastroTalentoRequestDTO;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfUtilsTest {

    @Test
    void acceptsValidMaskedAndUnmaskedCpf() {
        assertTrue(CpfUtils.valido("529.982.247-25"));
        assertTrue(CpfUtils.valido("52998224725"));
        assertEquals("529.982.247-25", CpfUtils.formatar("52998224725"));
    }

    @Test
    void rejectsInvalidDigitsAndSequences() {
        assertFalse(CpfUtils.valido("529.982.247-24"));
        assertFalse(CpfUtils.valido("000.000.000-00"));
        assertFalse(CpfUtils.valido("11111111111"));
        assertFalse(CpfUtils.valido("529982247251"));
        assertFalse(CpfUtils.valido("529.982.247-2A"));
    }

    @Test
    void talentRequestRequiresValidCpf() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var valido = new CadastroTalentoRequestDTO(
                    "Pessoa Teste", "pessoa@example.com", "123456", "529.982.247-25",
                    "senha-segura", "Porto Alegre", true, false);
            var invalido = new CadastroTalentoRequestDTO(
                    "Pessoa Teste", "pessoa@example.com", "123456", "111.111.111-11",
                    "senha-segura", "Porto Alegre", true, false);
            assertTrue(validator.validate(valido).isEmpty());
            assertTrue(validator.validate(invalido).stream()
                    .anyMatch(erro -> erro.getPropertyPath().toString().equals("cpfValido")));
        }
    }
}
