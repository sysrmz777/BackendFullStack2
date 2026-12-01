package com.almacen.service_ventas.controller;

import com.almacen.service_ventas.model.Detalle;
import com.almacen.service_ventas.service.DetalleService;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/detalles")
public class DetalleController {

    private final DetalleService detalleService;

    public DetalleController(DetalleService detalleService) {
        this.detalleService = detalleService;
    }

    @GetMapping
    public ResponseEntity<List<Detalle>> listar() {
        return ResponseEntity.ok(detalleService.listarTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Detalle> buscar(@NonNull @PathVariable Long id) {
        Detalle detalle = detalleService.buscarPorId(id);
        if (detalle == null) {
            throw new RuntimeException("Detalle no encontrado");
        }
        return ResponseEntity.ok(detalle);
    }

    @GetMapping("/venta/{idVenta}")
    public ResponseEntity<List<Detalle>> porVenta(@NonNull @PathVariable Long idVenta) {
        List<Detalle> detalles = detalleService.buscarPorVenta(idVenta);
        return ResponseEntity.ok(detalles);
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<List<Detalle>> porProducto(@NonNull @PathVariable Long idProducto) {
        List<Detalle> detalles = detalleService.buscarPorProducto(idProducto);
        return ResponseEntity.ok(detalles);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id) {
        detalleService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}