package com.almacen.service_ventas.repository;

import com.almacen.service_ventas.model.Venta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Date;
import java.util.List;

public interface VentaRepository extends JpaRepository<Venta, Long> {

    List<Venta> findByIdUsuario(Long idUsuario);
    List<Venta> findByMetodoPago(String metodoPago);
    List<Venta> findByFechaVenta(Date fechaVenta);

    @Query("""
           SELECT v.metodoPago, COUNT(v)
           FROM Venta v
           GROUP BY v.metodoPago
           """)
    List<Object[]> conteoVentasPorMetodoPago();

    List<Venta> findByTotalVentaGreaterThan(Integer monto);
}