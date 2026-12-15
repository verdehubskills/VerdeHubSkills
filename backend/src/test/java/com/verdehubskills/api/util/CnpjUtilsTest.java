package com.verdehubskills.api.util;

import org.junit.jupiter.api.Test;

import com.verdehubskills.api.dto.CriarRecrutadorRequestDTO;
import jakarta.validation.Validation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CnpjUtilsTest {

    @Test
    void acceptsValidMaskedAndUnmaskedCnpj() {
        assertTrue(CnpjUtils.valido("11.222.333/0001-81"));
        assertTrue(CnpjUtils.valido("11222333000181"));
        assertEquals("11.222.333/0001-81", CnpjUtils.formatar("11222333000181"));
    }

    @Test
    void rejectsInvalidDigitsAndSequences() {
        assertFalse(CnpjUtils.valido("11.222.333/0001-44"));
        assertFalse(CnpjUtils.valido("00.000.000/0000-00"));
        assertFalse(CnpjUtils.valido("11111111111111"));
        assertFalse(CnpjUtils.valido("1122233300018112345"));
        assertFalse(CnpjUtils.valido("11.222.333/0001-8A"));
    }

    @Test
    void recruiterRequestRejectsInvalidCnpjDuringBeanValidation() {
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            var validator = factory.getValidator();
            var valido = new CriarRecrutadorRequestDTO(
                    "Empresa", "Responsavel", "rh@empresa.com", null, null,
                    "11.222.333/0001-81", null);
            var invalido = new CriarRecrutadorRequestDTO(
                    "Empresa", "Responsavel", "rh@empresa.com", null, null,
                    "11.222.333/0001-44", null);
            assertTrue(validator.validate(valido).isEmpty());
            assertTrue(validator.validate(invalido).stream()
                    .anyMatch(erro -> erro.getPropertyPath().toString().equals("cnpjValido")));
        }
    }
}
