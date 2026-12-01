package com.almacen.service_ventas.repository;

import com.almacen.service_ventas.model.Detalle;
import org.springframework.data.jpa.repository.JpaRepository;


import java.util.List;


public interface DetalleRepository extends JpaRepository<Detalle, Long> 
{
    // Buscar todos los detalles de una venta específica
    List<Detalle> findByVentaIdVenta(Long idVenta);

    // Buscar detalles que incluyen un producto específico
    // (útil para saber en cuántas ventas apareció un producto)
    List<Detalle> findByIdProducto(Long idProducto);
}
