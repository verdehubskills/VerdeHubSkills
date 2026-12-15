package com.verdehubskills.api.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.verdehubskills.api.exception.EmailDeliveryException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
public class ResendEmailSender implements EmailSender {

    private static final Logger log = LoggerFactory.getLogger(ResendEmailSender.class);
    private static final URI RESEND_ENDPOINT = URI.create("https://api.resend.com/emails");

    private final ObjectMapper objectMapper;
    private final String apiKey;
    private final String remetente;
    private final HttpClient httpClient;

    public ResendEmailSender(ObjectMapper objectMapper,
                             @Value("${verdehub.email.resend-api-key:}") String apiKey,
                             @Value("${verdehub.email.from:}") String remetente) {
        this.objectMapper = objectMapper;
        this.apiKey = apiKey;
        this.remetente = remetente;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    }

    @Override
    public void enviarCodigo(String destinatario, String codigo, EmailCodePurpose finalidade) {
        if (apiKey.isBlank() || remetente.isBlank()) {
            throw new EmailDeliveryException("O envio de códigos por e-mail não está configurado.");
        }

        String descricao = finalidade.getDescription();
        Map<String, Object> mensagem = Map.of(
                "from", remetente,
                "to", List.of(destinatario),
                "subject", "Código de verificação VerdeHubSkills",
                "text", "Use o código " + codigo + " para " + descricao
                        + ". Ele expira em 10 minutos e pode ser usado uma única vez. "
                        + "Se você não solicitou este código, ignore esta mensagem.",
                "html", "<p>Use este código para " + descricao + ":</p>"
                        + "<p style=\"font-size:28px;font-weight:bold;letter-spacing:6px\">" + codigo + "</p>"
                        + "<p>Ele expira em 10 minutos e pode ser usado uma única vez. "
                        + "Se você não solicitou este código, ignore esta mensagem.</p>"
        );

        try {
            HttpRequest request = HttpRequest.newBuilder(RESEND_ENDPOINT)
                    .timeout(Duration.ofSeconds(10))
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(objectMapper.writeValueAsString(mensagem)))
                    .build();
            HttpResponse<Void> response = httpClient.send(request, HttpResponse.BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                log.warn("Resend recusou o envio de código (HTTP {}).", response.statusCode());
                throw new EmailDeliveryException("O serviço de e-mail recusou o envio do código.");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new EmailDeliveryException("O envio do código por e-mail foi interrompido.", ex);
        } catch (IOException ex) {
            throw new EmailDeliveryException("Não foi possível conectar ao serviço de e-mail.", ex);
        }
    }
}
