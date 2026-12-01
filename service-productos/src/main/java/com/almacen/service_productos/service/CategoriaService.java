package com.almacen.service_productos.service;

import com.almacen.service_productos.model.Categoria;
import com.almacen.service_productos.repository.CategoriaRepository;
import com.almacen.service_productos.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public CategoriaService(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    public List<Categoria> listar() {
        return categoriaRepository.findAll();
    }

    public Categoria buscarPorId(Long id) {
        return categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada con ID: " + id));
    }

    public Categoria crear(Categoria categoria) {
        String nombre = categoria.getNombre() != null ? categoria.getNombre().trim() : "";
        if (nombre.length() < 3) {
            throw new IllegalArgumentException("El nombre de la categoría debe tener al menos 3 caracteres.");
        }
        if (categoriaRepository.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException("Ya existe una categoría con ese nombre.");
        }
        categoria.setNombre(nombre);
        if (categoria.getDescripcion() == null || categoria.getDescripcion().isBlank()) {
            categoria.setDescripcion("Productos de " + nombre);
        }
        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(Long id, Categoria datos) {
        Categoria existente = buscarPorId(id);
        if (datos.getNombre() != null && !datos.getNombre().isBlank()) {
            existente.setNombre(datos.getNombre().trim());
        }
        if (datos.getDescripcion() != null) {
            existente.setDescripcion(datos.getDescripcion().trim());
        }
        return categoriaRepository.save(existente);
    }

    public void eliminar(Long id) {
        Categoria existente = buscarPorId(id);
        long asociados = productoRepository.countByCategoriaId(existente.getId());
        if (asociados > 0) {
            throw new IllegalArgumentException("No se puede eliminar una categoría que tiene productos asociados.");
        }
        categoriaRepository.delete(existente);
    }
}
