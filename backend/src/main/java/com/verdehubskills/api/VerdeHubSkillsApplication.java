package com.verdehubskills.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class VerdeHubSkillsApplication {

    public static void main(String[] args) {
        SpringApplication.run(VerdeHubSkillsApplication.class, args);
    }
}
