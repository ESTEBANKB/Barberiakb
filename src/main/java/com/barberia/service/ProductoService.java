package com.barberia.service;

import com.barberia.entity.Producto;
import com.barberia.repository.ProductoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ProductoService {

    @Autowired
    private ProductoRepository productoRepository;

    public List<Producto> obtenerTodos() {
        return productoRepository.findAll();
    }

    public List<Producto> obtenerActivos() {
        return productoRepository.findAll().stream()
                .filter(producto -> Boolean.TRUE.equals(producto.getActivo()))
                .sorted(Comparator.comparing(Producto::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<Producto> buscarPorNombre(String texto) {
        if (texto == null || texto.isBlank()) {
            return obtenerActivos();
        }
        String filtro = texto.trim().toLowerCase();
        return obtenerActivos().stream()
                .filter(producto -> producto.getNombre() != null && producto.getNombre().toLowerCase().contains(filtro))
                .toList();
    }

    public Optional<Producto> obtenerPorId(Long id) {
        return productoRepository.findById(id);
    }

    public Producto guardar(Producto producto) {
        return productoRepository.save(producto);
    }

    public void eliminar(Long id) {
        productoRepository.deleteById(id);
    }
}

