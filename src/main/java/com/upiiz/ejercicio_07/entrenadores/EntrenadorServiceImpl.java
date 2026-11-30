package com.upiiz.ejercicio_07.entrenadores;

import com.upiiz.ejercicio_07.entrenadores.dto.EntrenadorDto;
import com.upiiz.ejercicio_07.entrenadores.dto.NuevoEntrenadorDto;
import com.upiiz.ejercicio_07.entrenadores.entities.EntrenadorEntity;
import com.upiiz.ejercicio_07.exception.ConflictoException;
import com.upiiz.ejercicio_07.exception.RecursoNoEncontradoException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class EntrenadorServiceImpl implements EntrenadorService {


    @Autowired
    private EntrenadorRepository entrenadorRepository;

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public EntrenadorDto save(NuevoEntrenadorDto nuevoEntrenadorDto) {
        // Regla de negocio: el correo no puede repetirse (sin distinguir mayúsculas)
        entrenadorRepository.findByCorreoIgnoreCase(nuevoEntrenadorDto.getCorreo()).ifPresent(e -> {
            throw new ConflictoException("El correo ya existe en el sistema");
        });

        EntrenadorEntity guardado = entrenadorRepository.save(new EntrenadorEntity(
                nuevoEntrenadorDto.getNombre(),
                nuevoEntrenadorDto.getEspecialidad(),
                nuevoEntrenadorDto.getExperiencia(),
                nuevoEntrenadorDto.getCorreo()
        ));
        return aDto(guardado);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','CONSULTA')")
    public List<EntrenadorDto> findAll() {
        return entrenadorRepository.findAll().stream().map(this::aDto).collect(Collectors.toList());
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','CONSULTA')")
    public EntrenadorDto findById(Long id) {
        return entrenadorRepository.findById(id)
                .map(this::aDto)
                .orElseThrow(() -> new RecursoNoEncontradoException("El entrenador con ID " + id + " no existe"));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public EntrenadorDto update(Long id, NuevoEntrenadorDto updateEntrenadorDto) {
        EntrenadorEntity entrenador = entrenadorRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("El entrenador con ID " + id + " no existe"));

        // El correo puede quedarse igual, pero no puede ser el de OTRO entrenador
        entrenadorRepository.findByCorreoIgnoreCase(updateEntrenadorDto.getCorreo())
                .filter(otro -> !otro.getId().equals(id))
                .ifPresent(otro -> {
                    throw new ConflictoException("El correo ya pertenece a otro entrenador");
                });

        entrenador.setNombre(updateEntrenadorDto.getNombre());
        entrenador.setEspecialidad(updateEntrenadorDto.getEspecialidad());
        entrenador.setExperiencia(updateEntrenadorDto.getExperiencia());
        entrenador.setCorreo(updateEntrenadorDto.getCorreo());

        return aDto(entrenadorRepository.save(entrenador));
    }

    @Override
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(Long id) {
        if (!entrenadorRepository.existsById(id)) {
            throw new RecursoNoEncontradoException("El entrenador con ID " + id + " no existe");
        }
        entrenadorRepository.deleteById(id);
    }

    @Override
    @PreAuthorize("hasAnyRole('ADMIN','CONSULTA')")
    public List<EntrenadorDto> buscarPorNombre(String nombre) {
        return entrenadorRepository.findByNombreContainingIgnoreCase(nombre)
                .stream().map(this::aDto).collect(Collectors.toList());
    }

    private EntrenadorDto aDto(EntrenadorEntity e) {
        return new EntrenadorDto(e.getId(), e.getNombre(), e.getEspecialidad(), e.getExperiencia(), e.getCorreo());
    }
}