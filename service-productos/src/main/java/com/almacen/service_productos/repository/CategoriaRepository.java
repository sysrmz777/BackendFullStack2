package com.almacen.service_productos.repository;

import com.almacen.service_productos.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    Optional<Categoria> findFirstByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCase(String nombre);
}
