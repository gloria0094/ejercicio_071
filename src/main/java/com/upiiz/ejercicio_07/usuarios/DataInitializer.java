package com.upiiz.ejercicio_07.usuarios;

import com.upiiz.ejercicio_07.usuarios.entities.Rol;
import com.upiiz.ejercicio_07.usuarios.entities.UsuarioEntity;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("admin", "admin123", Rol.ADMIN);
        crearSiNoExiste("consulta", "consulta123", Rol.CONSULTA);
    }

    private void crearSiNoExiste(String username, String passwordPlano, Rol rol) {
        if (!usuarioRepository.existsByUsername(username)) {
            usuarioRepository.save(new UsuarioEntity(username, passwordEncoder.encode(passwordPlano), rol));
        }
    }
}
