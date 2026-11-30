package com.upiiz.ejercicio_07.entrenadores.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class NuevoEntrenadorDto {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre admite máximo 100 caracteres")
    @Schema(description = "Nombre completo del entrenador", example = "Carlos Pérez")
    private String nombre;

    @NotBlank(message = "La especialidad es obligatoria")
    @Size(max = 100, message = "La especialidad admite máximo 100 caracteres")
    @Schema(description = "Especialidad deportiva", example = "Natación")
    private String especialidad;

    @NotBlank(message = "La experiencia es obligatoria")
    @Pattern(regexp = "\\d{1,2}", message = "La experiencia debe ser un número de años entre 0 y 99")
    @Schema(description = "Años de experiencia", example = "5")
    private String experiencia;

    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El correo no tiene un formato válido")
    @Size(max = 100, message = "El correo admite máximo 100 caracteres")
    @Schema(description = "Correo electrónico único", example = "carlos@email.com")
    private String correo;

    public NuevoEntrenadorDto() {
    }

    public NuevoEntrenadorDto(String nombre, String especialidad, String experiencia, String correo) {
        this.nombre = nombre;
        this.especialidad = especialidad;
        this.experiencia = experiencia;
        this.correo = correo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getExperiencia() {
        return experiencia;
    }

    public void setExperiencia(String experiencia) {
        this.experiencia = experiencia;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
