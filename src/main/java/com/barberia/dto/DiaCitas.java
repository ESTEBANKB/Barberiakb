package com.barberia.dto;

import com.barberia.entity.Cita;

import java.time.LocalDate;
import java.util.List;

public class DiaCitas {

    private final LocalDate fecha;
    private final String titulo;
    private final List<Cita> citas;

    public DiaCitas(LocalDate fecha, String titulo, List<Cita> citas) {
        this.fecha = fecha;
        this.titulo = titulo;
        this.citas = citas;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getTitulo() {
        return titulo;
    }

    public List<Cita> getCitas() {
        return citas;
    }

    public int getCantidad() {
        return citas != null ? citas.size() : 0;
    }
}
