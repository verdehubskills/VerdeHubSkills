package com.verdehubskills.api.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

/**
 * Configuração de segurança (padrão Spring Security 6 / Boot 3): SecurityFilterChain,
 * requestMatchers, jakarta.servlet, sessão stateless e BCrypt. Sem WebSecurityConfigurerAdapter
 * e sem antMatchers.
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;
    private final String origensPermitidas;

    public SecurityConfig(
            JwtAuthenticationFilter jwtFilter,
            @Value("${verdehub.cors.origens:*}") String origensPermitidas
    ) {
        this.jwtFilter = jwtFilter;
        this.origensPermitidas = origensPermitidas;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .sessionManagement(sess -> sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // público: front estático, saúde, login, cadastro de talento e documentos legais
                .requestMatchers("/", "/index.html", "/app.js", "/styles.css", "/data/**", "/favicon.ico").permitAll()
                .requestMatchers("/privacidade.html", "/termos.html", "/documentos/**", "/404.html",
                        "/manifest.webmanifest").permitAll()
                .requestMatchers("/uploads/**", "/error/**").permitAll()
                .requestMatchers("/api/fotos/**").permitAll()
                .requestMatchers("/actuator/health", "/api/health").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login", "/api/auth/cadastro").permitAll()
                // administração: só ADMIN
                .requestMatchers("/api/admin/**", "/api/validacao/**", "/api/moderacao/**").hasRole("ADMIN")
                // triagem e recrutamento: só RECRUTADOR (regra de dono da vaga no serviço)
                .requestMatchers("/api/ranking", "/api/recrutamento/**", "/api/vagas/*/candidatos").hasRole("RECRUTADOR")
                .requestMatchers("/api/candidaturas/vaga").hasAnyRole("RECRUTADOR", "ADMIN")
                // resto da API: qualquer usuário autenticado
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((req, res, e) -> escrever(res, HttpStatus.UNAUTHORIZED,
                        "{\"erro\":\"Autenticação necessária. Faça login para continuar.\"}"))
                .accessDeniedHandler((req, res, e) -> escrever(res, HttpStatus.FORBIDDEN,
                        "{\"erro\":\"Seu perfil não tem permissão para esta ação.\"}"))
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    private static void escrever(jakarta.servlet.http.HttpServletResponse res, HttpStatus status, String corpo)
            throws java.io.IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        res.setCharacterEncoding("UTF-8");
        res.getWriter().write(corpo);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        List<String> origens = Arrays.stream(origensPermitidas.split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
        if (origens.contains("*")) {
            cfg.setAllowedOriginPatterns(List.of("*"));
        } else {
            cfg.setAllowedOrigins(origens);
        }
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cfg.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }
}
