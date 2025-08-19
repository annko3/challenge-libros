package com.alura.literatura.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DatosAutor(
        @JsonAlias("name") String nombre,
        @JsonAlias("birth_year") String fechaDeNacimiento,
        @JsonAlias ("death_year") String fechaDeFallecimiento
){
    @Override
    public String toString() {
        return "Nombre " + nombre + "\n" +
                "Fecha De Nacimiento " + (fechaDeNacimiento != null ? fechaDeNacimiento : "Desconocida") + "\n" +
                "Fecha de Fallecimiento " + (fechaDeFallecimiento != null ? fechaDeFallecimiento : "Desconocida");
    }
}
