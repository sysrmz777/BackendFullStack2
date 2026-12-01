package com.almacen.service_carrito.repository;

import com.almacen.service_carrito.model.CarritoItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CarritoRepository extends JpaRepository<CarritoItem, Long> {
    List<CarritoItem> findByIdUsuarioOrderByIdItemAsc(Long idUsuario);
    Optional<CarritoItem> findByIdUsuarioAndIdProducto(Long idUsuario, Long idProducto);
    void deleteByIdUsuarioAndIdProducto(Long idUsuario, Long idProducto);
    void deleteByIdUsuario(Long idUsuario);
}
