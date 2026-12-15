package com.verdehubskills.api.exception;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    @Test
    void malformedRequestBodyReturnsBadRequest() {
        var exception = new HttpMessageNotReadableException(
                "Malformed JSON", new MockHttpInputMessage(new byte[0]));

        var response = new GlobalExceptionHandler().handleUnreadableBody(exception);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals(400, response.getBody().get("status"));
        assertEquals("Corpo da requisicao invalido", response.getBody().get("error"));
    }

    @Test
    void springAccessDeniedReturnsForbidden() {
        var response = new GlobalExceptionHandler().handleSpringAccessDenied(
                new AccessDeniedException("forbidden"));

        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
        assertEquals(403, response.getBody().get("status"));
        assertEquals("Acesso negado", response.getBody().get("error"));
    }

    @Test
    void emailCodeRateLimitReturnsTooManyRequests() {
        var response = new GlobalExceptionHandler().handleEmailCodeRateLimit(
                new com.verdehubskills.api.exception.EmailCodeRateLimitException("Aguarde e tente novamente."));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
        assertEquals(429, response.getBody().get("status"));
    }

    @Test
    void genericErrorDoesNotExposeInternalExceptionMessage() {
        var response = new GlobalExceptionHandler().handleGenericException(
                new IllegalStateException("database password must not be exposed"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Ocorreu um erro interno.", response.getBody().get("message"));
    }
}
