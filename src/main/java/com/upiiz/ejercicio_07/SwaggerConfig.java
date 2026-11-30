package com.upiiz.ejercicio_07;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "API de Practica II - Entrenadores",
                description = "Documentación oficial de la API REST para el manejo de entrenadores con Spring Boot y H2",
                termsOfService = "https://www.upiiz.ipn.mx/terminos",
                contact = @Contact(
                        name = "Gloria Leticia González Troncoso",
                        email = "ggonzalest2201@alumno.ipn.edu.mx",
                        url = "https://www.upiiz.ipn.mx"
                ),
                license = @License(
                        name = "Licencia",
                        url = "https://opensource.org/licenses/MIT"
                ),
                version = "1.0.0"
        ),
        servers = {
                @Server(url = "http://localhost:8080", description = "Servidor Local de Desarrollo")
        }
)


public class SwaggerConfig {
}
