package com.upiiz.ejercicio_07.entrenadores;

import com.upiiz.ejercicio_07.entrenadores.dto.EntrenadorDto;
import com.upiiz.ejercicio_07.entrenadores.dto.NuevoEntrenadorDto;
import com.upiiz.ejercicio_07.entrenadores.entities.EntrenadorEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.Link;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.*;

@RestController
@RequestMapping("/api/v1/entrenadores")
@Tag(name = "Entrenadores", description = "Endpoints para la gestión de entrenadores con HATEOAS y JWT")
@SecurityRequirement(name = "bearerAuth")
public class EntrenadorController {

    @Autowired
    private EntrenadorService entrenadorService;

    @Autowired
    private EntrenadorModelAssembler assembler;

    // 1. Listar todos (ADMIN y CONSULTA)
    @Operation(summary = "Listar todos los entrenadores", description = "Retorna la colección con sus enlaces HATEOAS. Los enlaces de escritura solo aparecen para ADMIN.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
            @ApiResponse(responseCode = "401", description = "Sin token o token inválido")
    })
    @GetMapping
    public ResponseEntity<CollectionModel<EntrenadorDto>> listarEntrenadores() {
        List<EntrenadorDto> entrenadores = entrenadorService.findAll();
        Link self = linkTo(methodOn(EntrenadorController.class).listarEntrenadores()).withSelfRel();
        return ResponseEntity.ok(assembler.coleccion(entrenadores, self));
    }

    // 2. Obtener por ID (ADMIN y CONSULTA)
    @Operation(summary = "Obtener un entrenador por ID", description = "Devuelve el entrenador con enlaces HATEOAS (Nivel 3 de Richardson).")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Entrenador encontrado"),
            @ApiResponse(responseCode = "404", description = "Entrenador no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntrenadorDto> obtenerEntrenadorPorId(@PathVariable Long id) {
        // Si no existe, el servicio lanza RecursoNoEncontradoException -> 404
        return ResponseEntity.ok(assembler.conEnlaces(entrenadorService.findById(id)));
    }

    // 3. Crear (solo ADMIN)
    @Operation(summary = "Crear un nuevo entrenador", description = "Registra un entrenador. Valida los datos y que el correo no esté duplicado.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Entrenador creado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "El rol no tiene permiso"),
            @ApiResponse(responseCode = "409", description = "El correo ya existe")
    })
    @PostMapping
    public ResponseEntity<EntrenadorDto> crearEntrenador(@Valid @RequestBody NuevoEntrenadorDto nuevoEntrenadorDto) {
        EntrenadorDto nuevo = assembler.conEnlaces(entrenadorService.save(nuevoEntrenadorDto));
        // Cabecera Location apuntando al recurso recién creado
        URI ubicacion = linkTo(methodOn(EntrenadorController.class).obtenerEntrenadorPorId(nuevo.getId())).toUri();
        return ResponseEntity.created(ubicacion).body(nuevo);
    }

    // 4. Actualizar (solo ADMIN)
    @Operation(summary = "Actualizar un entrenador", description = "Modifica los datos de un entrenador existente.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Entrenador actualizado con éxito"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos"),
            @ApiResponse(responseCode = "403", description = "El rol no tiene permiso"),
            @ApiResponse(responseCode = "404", description = "Entrenador no encontrado"),
            @ApiResponse(responseCode = "409", description = "El correo ya pertenece a otro entrenador")
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntrenadorDto> actualizarEntrenador(@PathVariable Long id,
                                                              @Valid @RequestBody NuevoEntrenadorDto updateEntrenadorDto) {
        return ResponseEntity.ok(assembler.conEnlaces(entrenadorService.update(id, updateEntrenadorDto)));
    }

    // 5. Eliminar (solo ADMIN)
    @Operation(summary = "Eliminar un entrenador", description = "Elimina un entrenador usando su ID.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Eliminado correctamente"),
            @ApiResponse(responseCode = "403", description = "El rol no tiene permiso"),
            @ApiResponse(responseCode = "404", description = "Entrenador no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarEntrenador(@PathVariable Long id) {
        // Ya no se captura Exception: así un error de permisos no se confunde con un 404
        entrenadorService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // 6. Buscar por nombre (ADMIN y CONSULTA)
    @Operation(summary = "Buscar entrenadores por nombre", description = "Busca por coincidencia parcial, sin distinguir mayúsculas.")
    @GetMapping("/buscar")
    public ResponseEntity<CollectionModel<EntrenadorDto>> buscarPorNombre(@RequestParam String nombre) {
        List<EntrenadorDto> entrenadores = entrenadorService.buscarPorNombre(nombre);
        Link self = linkTo(methodOn(EntrenadorController.class).buscarPorNombre(nombre)).withSelfRel();

        CollectionModel<EntrenadorDto> modelo = assembler.coleccion(entrenadores, self);
        modelo.add(linkTo(methodOn(EntrenadorController.class).listarEntrenadores()).withRel("entrenadores-lista"));
        return ResponseEntity.ok(modelo);
    }
}
