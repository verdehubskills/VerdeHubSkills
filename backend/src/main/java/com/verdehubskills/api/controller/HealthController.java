package com.verdehubskills.api.controller;

import com.verdehubskills.api.dto.HealthResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.time.OffsetDateTime;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class HealthController {

    private final DataSource dataSource;

    public HealthController(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @GetMapping("/health")
    public ResponseEntity<HealthResponseDTO> checkHealth() {
        try (Connection connection = dataSource.getConnection()) {
            boolean isValid = connection.isValid(2);
            if (isValid) {
                return ResponseEntity.ok(new HealthResponseDTO(
                        "UP",
                        "verdehubskills-api",
                        "CONNECTED",
                        OffsetDateTime.now()
                ));
            }
        } catch (Exception ignored) {
        }

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new HealthResponseDTO(
                "DOWN",
                "verdehubskills-api",
                "DISCONNECTED",
                OffsetDateTime.now()
        ));
    }
}
