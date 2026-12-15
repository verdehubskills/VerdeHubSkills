package com.verdehubskills.api.config;

import com.verdehubskills.api.model.Usuario;
import com.verdehubskills.api.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@Profile("prod")
public class ProductionAdminBootstrap implements ApplicationRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public ProductionAdminBootstrap(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${verdehub.bootstrap-admin.email:}") String email,
            @Value("${verdehub.bootstrap-admin.password:}") String password) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email == null ? "" : email.trim().toLowerCase();
        this.password = password == null ? "" : password;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.length() < 16) {
            throw new IllegalStateException(
                    "Configure ADMIN_EMAIL e ADMIN_PASSWORD (mínimo 16 caracteres) para iniciar em produção.");
        }

        if (!usuarioRepository.findByPapelOrderByEmailAsc(Usuario.PAPEL_ADMIN).isEmpty()) {
            return;
        }

        var existing = usuarioRepository.buscarPorEmail(email);
        if (existing.isPresent()) {
            throw new IllegalStateException("ADMIN_EMAIL já pertence a uma conta que não é ADMIN.");
        }

        Usuario admin = new Usuario();
        admin.setEmail(email);
        admin.setSenhaHash(passwordEncoder.encode(password));
        admin.setPapel(Usuario.PAPEL_ADMIN);
        admin.setAtivo(Boolean.TRUE);
        admin.setPendente(Boolean.FALSE);
        admin.setTrocarSenha(Boolean.FALSE);
        usuarioRepository.save(admin);
    }
}
