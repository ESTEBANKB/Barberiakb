package com.barberia.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@Entity
@Table(name = "clientes")
public class Cliente {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cliente")
    private Long idCliente;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", unique = true)
    private Usuario usuario;
    
    @Column(name = "documento", nullable = false, unique = true, length = 50)
    private String documento;
    
    @Column(name = "nombres", nullable = false, length = 80)
    private String nombres;
    
    @Column(name = "apellidos", nullable = false, length = 80)
    private String apellidos;
    
    @Column(name = "correo", unique = true, length = 150)
    private String correo;
    
    @Column(name = "telefono", length = 20)
    private String telefono;
    
    @Column(name = "notas", length = 250)
    private String notas;
    
    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();
}

