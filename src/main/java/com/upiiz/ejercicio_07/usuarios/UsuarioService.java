package com.upiiz.ejercicio_07.usuarios;

import com.upiiz.ejercicio_07.usuarios.entities.Rol;
import com.upiiz.ejercicio_07.usuarios.entities.UsuarioEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<UsuarioEntity> getUserByUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }

    /**
     * Registro público: SIEMPRE crea usuarios con rol CONSULTA.
     * Si el cliente pudiera elegir su rol, cualquiera se registraría como ADMIN.
     */
    public UsuarioEntity registrar(String username, String passwordPlano) {
        UsuarioEntity usuario = new UsuarioEntity(username, passwordEncoder.encode(passwordPlano), Rol.CONSULTA);
        return usuarioRepository.save(usuario);
    }
}
