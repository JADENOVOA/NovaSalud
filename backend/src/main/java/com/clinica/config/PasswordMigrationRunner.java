package com.clinica.config;

import com.clinica.entity.Usuario;
import com.clinica.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.regex.Pattern;

/**
 * Migración automática al arrancar:
 *  - Cifra con BCrypt toda contraseña que siga en texto plano (p. ej. las de database.sql).
 *  - Normaliza roles sin prefijo (ADMIN -> ROLE_ADMIN).
 * Es idempotente: los hashes BCrypt existentes NO se vuelven a cifrar.
 */
@Component
@Order(1)
public class PasswordMigrationRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(PasswordMigrationRunner.class);
    private static final Pattern BCRYPT = Pattern.compile("^\\$2[aby]?\\$\\d{2}\\$[./A-Za-z0-9]{53}$");

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PasswordMigrationRunner(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        int passwords = 0;
        int roles = 0;
        for (Usuario u : usuarioRepository.findAll()) {
            boolean cambio = false;

            String pass = u.getPassword();
            if (pass != null && !pass.isBlank() && !BCRYPT.matcher(pass).matches()) {
                u.setPassword(passwordEncoder.encode(pass));
                passwords++;
                cambio = true;
            }

            String rolNormalizado = Roles.normalizar(u.getRol());
            if (rolNormalizado != null && !rolNormalizado.equals(u.getRol())) {
                u.setRol(rolNormalizado);
                roles++;
                cambio = true;
            }

            if (cambio) usuarioRepository.save(u);
        }
        if (passwords > 0 || roles > 0) {
            log.info("Migración de seguridad: {} contraseña(s) cifradas con BCrypt, {} rol(es) normalizados.", passwords, roles);
        }
    }
}
