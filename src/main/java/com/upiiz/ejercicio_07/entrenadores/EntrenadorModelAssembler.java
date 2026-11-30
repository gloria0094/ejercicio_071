package com.upiiz.ejercicio_07.entrenadores;

import com.upiiz.ejercicio_07.entrenadores.dto.EntrenadorDto;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class EntrenadorModelAssembler {

    // Un solo entrenador (GET por id, POST, PUT y cada elemento de una lista)
    public EntrenadorDto conEnlaces(EntrenadorDto entrenador) {
        Long id = entrenador.getId();

        entrenador.add(linkTo(methodOn(EntrenadorController.class).obtenerEntrenadorPorId(id)).withSelfRel());
        entrenador.add(linkTo(methodOn(EntrenadorController.class).listarEntrenadores()).withRel("entrenadores-lista"));

        if (esAdmin()) {
            entrenador.add(linkTo(methodOn(EntrenadorController.class).actualizarEntrenador(id, null)).withRel("actualizar"));
            entrenador.add(linkTo(methodOn(EntrenadorController.class).eliminarEntrenador(id)).withRel("eliminar"));
        }
        return entrenador;
    }

    // Una colección (listado o resultado de búsqueda)
    public CollectionModel<EntrenadorDto> coleccion(List<EntrenadorDto> entrenadores, Link self) {
        entrenadores.forEach(this::conEnlaces);

        CollectionModel<EntrenadorDto> modelo = CollectionModel.of(entrenadores, self);

        // Link con plantilla para descubrir la búsqueda: /buscar{?nombre}
        String urlBuscar = linkTo(EntrenadorController.class).slash("buscar").toUri().toString();
        modelo.add(Link.of(urlBuscar + "{?nombre}", "buscar"));

        if (esAdmin()) {
            modelo.add(linkTo(methodOn(EntrenadorController.class).crearEntrenador(null)).withRel("crear"));
        }
        return modelo;
    }

    private boolean esAdmin() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

}
