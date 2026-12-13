package com.verdehubskills.api.security;

import com.verdehubskills.api.model.Usuario;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

/**
 * Lê o header Authorization: Bearer &lt;token&gt; e popula o SecurityContext com
 * ROLE_TALENTO / ROLE_RECRUTADOR / ROLE_ADMIN. Sem token válido, a requisição segue
 * anônima e o SecurityConfig decide o que fazer (401/403).
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final TokenService tokenService;

    public JwtAuthenticationFilter(TokenService tokenService) {
        this.tokenService = tokenService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7).trim();
            Claims claims = tokenService.ler(token);
            if (claims != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                String papel = String.valueOf(claims.get("papel"));
                UsuarioAutenticado principal = new UsuarioAutenticado(
                        Integer.valueOf(claims.getSubject()),
                        claims.get("email", String.class),
                        papel,
                        claims.get("talentoId", Integer.class),
                        claims.get("recrutadorId", Integer.class),
                        Boolean.TRUE.equals(claims.get("trocarSenha", Boolean.class))
                );
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                        principal, null, List.of(new SimpleGrantedAuthority("ROLE_" + papel)));
                auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(auth);
            }
        }
        chain.doFilter(request, response);
    }

    /** Quem está autenticado nesta requisição, do jeito que o token diz. */
    public record UsuarioAutenticado(
            Integer usuarioId,
            String email,
            String papel,
            Integer talentoId,
            Integer recrutadorId,
            boolean trocarSenha
    ) {
        public boolean isAdmin() { return Usuario.PAPEL_ADMIN.equals(papel); }
        public boolean isRecrutador() { return Usuario.PAPEL_RECRUTADOR.equals(papel); }
        public boolean isTalento() { return Usuario.PAPEL_TALENTO.equals(papel); }
    }
}
