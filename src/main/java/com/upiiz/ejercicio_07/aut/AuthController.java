package com.upiiz.ejercicio_07.aut;

import com.upiiz.ejercicio_07.aut.dto.LoginRequest;
import com.upiiz.ejercicio_07.aut.dto.RegistroRequest;
import com.upiiz.ejercicio_07.usuarios.entities.UsuarioEntity;
import com.upiiz.ejercicio_07.security.JwtService;
import com.upiiz.ejercicio_07.usuarios.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión (devuelve el JWT)")
public class AuthController {

    private final UsuarioService usuarioService;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthController(UsuarioService usuarioService, JwtService jwtService,
                          AuthenticationManager authenticationManager) {
        this.usuarioService = usuarioService;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
    }

    @Operation(summary = "Registrar un usuario", description = "Crea un usuario con rol CONSULTA.")
    @PostMapping("/registro")
    public ResponseEntity<?> registrar(@Valid @RequestBody RegistroRequest request) {
        if (usuarioService.getUserByUsername(request.username()).isPresent()) {
            return ResponseEntity.status(409).body(
                    Map.of("estado", 0, "mensaje", "El usuario ya existe"));
        }
        UsuarioEntity usuario = usuarioService.registrar(request.username(), request.password());
        // Nunca devolvemos el hash de la contraseña
        return ResponseEntity.status(201).body(
                Map.of("estado", 1,
                        "mensaje", "Usuario registrado",
                        "usuario", Map.of(
                                "id", usuario.getId(),
                                "username", usuario.getUsername(),
                                "rol", usuario.getRol().name())));
    }

    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales y devuelve un JWT firmado.")
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        try {
            // Aquí SÍ se verifica la contraseña (BCrypt) contra la BD
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.username(), request.password()));

            UsuarioEntity usuario = (UsuarioEntity) authentication.getPrincipal();
            String token = jwtService.generateJwtToken(usuario.getUsername(), usuario.getRol().name());

            return ResponseEntity.ok(
                    Map.of("estado", 1,
                            "mensaje", "Usuario logueado",
                            "token", token,
                            "tipo", "Bearer",
                            "usuario", Map.of(
                                    "username", usuario.getUsername(),
                                    "rol", usuario.getRol().name())));
        } catch (AuthenticationException e) {
            // Mismo mensaje si el usuario no existe o la contraseña es incorrecta
            return ResponseEntity.status(401).body(
                    Map.of("estado", 0, "mensaje", "Credenciales incorrectas"));
        }
    }
}
