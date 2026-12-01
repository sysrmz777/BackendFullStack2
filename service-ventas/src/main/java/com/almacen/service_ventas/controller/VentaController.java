package com.almacen.service_ventas.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.almacen.service_ventas.model.Venta;
import com.almacen.service_ventas.service.VentaService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/ventas")
public class VentaController {

    private final VentaService ventaService;

    public VentaController(VentaService ventaService) {
        this.ventaService = ventaService;
    }

    @GetMapping
    public ResponseEntity<List<Venta>> listar() {
        return ResponseEntity.ok(ventaService.listarVentas());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Venta> buscar(@NonNull @PathVariable Long id) {
        Venta venta = ventaService.buscarPorId(id);
        if (venta == null) {
            throw new RuntimeException("Venta no encontrada");
        }
        return ResponseEntity.ok(venta);
    }

    @PostMapping
    public ResponseEntity<Venta> guardar(
            @RequestHeader(value = "X-User-Id", required = false) String userIdHeader,
            @NonNull @Valid @RequestBody Venta venta) {
        if (venta.getIdUsuario() == null && userIdHeader != null && !userIdHeader.isBlank()) {
            try {
                venta.setIdUsuario(Long.parseLong(userIdHeader.trim()));
            } catch (NumberFormatException ignored) {
            }
        }
        return ResponseEntity.ok(ventaService.guardarVenta(venta));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Venta> actualizar(@NonNull @PathVariable Long id, @NonNull @Valid @RequestBody Venta venta) {
        Venta actualizada = ventaService.actualizar(id, venta);
        if (actualizada == null) {
            throw new RuntimeException("Venta no encontrada");
        }
        return ResponseEntity.ok(actualizada);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@NonNull @PathVariable Long id) {
        ventaService.eliminarVenta(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/usuario/{idUsuario}")
    public ResponseEntity<List<Venta>> porUsuario(@NonNull @PathVariable Long idUsuario) {
        List<Venta> ventas = ventaService.buscarPorUsuario(idUsuario);
        return ResponseEntity.ok(ventas);
    }

    @GetMapping("/pago/{metodoPago}")
    public ResponseEntity<List<Venta>> porMetodoPago(@NonNull @PathVariable String metodoPago) {
        List<Venta> ventas = ventaService.buscarPorMetodoPago(metodoPago);
        return ResponseEntity.ok(ventas);
    }
}
