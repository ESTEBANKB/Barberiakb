package com.barberia.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "usuarios")
public class Usuario {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_rol", nullable = false)
    private Rol rol;
    
    @Column(name = "documento", nullable = false, unique = true, length = 50)
    private String documento;
    
    @Column(name = "nombres", nullable = false, length = 80)
    private String nombres;
    
    @Column(name = "apellidos", nullable = false, length = 80)
    private String apellidos;
    
    @Column(name = "correo", nullable = false, unique = true, length = 150)
    private String correo;
    
    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "foto_url", length = 255)
    private String fotoUrl;

    @Column(name = "notas", length = 250)
    private String notas;
    
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
    
    @Column(name = "activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();
}

