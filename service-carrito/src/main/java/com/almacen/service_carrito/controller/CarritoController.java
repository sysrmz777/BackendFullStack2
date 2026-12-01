package com.almacen.service_carrito.controller;

import com.almacen.service_carrito.dto.CarritoItemDTO;
import com.almacen.service_carrito.dto.CarritoItemRequest;
import com.almacen.service_carrito.service.CarritoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/carrito")
@Tag(name = "Carrito de Compras", description = "Persistencia en MySQL (db_carrito) del carrito por usuario autenticado")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    private Long exigirUsuario(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new IllegalArgumentException("No se identificó el usuario autenticado (X-User-Id).");
        }
        return Long.parseLong(userIdHeader.trim());
    }

    @Operation(summary = "Obtener los ítems del carrito del usuario autenticado")
    @GetMapping
    public ResponseEntity<List<CarritoItemDTO>> obtenerCarrito(@RequestHeader("X-User-Id") String userIdHeader) {
        return ResponseEntity.ok(carritoService.listarPorUsuario(exigirUsuario(userIdHeader)));
    }

    @Operation(summary = "Agregar o sumar un producto en el carrito (MySQL db_carrito)")
    @PostMapping("/items")
    public ResponseEntity<List<CarritoItemDTO>> agregarItem(
            @RequestHeader("X-User-Id") String userIdHeader,
            @RequestBody CarritoItemRequest request) {
        return ResponseEntity.ok(carritoService.agregarProducto(exigirUsuario(userIdHeader), request));
    }

    @Operation(summary = "Actualizar cantidad de un producto en el carrito")
    @PutMapping("/items/{idProducto}")
    public ResponseEntity<List<CarritoItemDTO>> actualizarItem(
            @RequestHeader("X-User-Id") String userIdHeader,
            @PathVariable Long idProducto,
            @RequestBody CarritoItemRequest request) {
        return ResponseEntity.ok(carritoService.actualizarCantidad(exigirUsuario(userIdHeader), idProducto, request));
    }

    @Operation(summary = "Eliminar un producto específico del carrito")
    @DeleteMapping("/items/{idProducto}")
    public ResponseEntity<List<CarritoItemDTO>> eliminarItem(
            @RequestHeader("X-User-Id") String userIdHeader,
            @PathVariable Long idProducto) {
        return ResponseEntity.ok(carritoService.eliminarItem(exigirUsuario(userIdHeader), idProducto));
    }

    @Operation(summary = "Vaciar completamente el carrito del usuario autenticado")
    @DeleteMapping
    public ResponseEntity<Void> vaciar(@RequestHeader("X-User-Id") String userIdHeader) {
        carritoService.vaciarCarrito(exigirUsuario(userIdHeader));
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Vaciar el carrito de un usuario específico (uso interno desde service-ventas)")
    @DeleteMapping("/usuario/{idUsuario}")
    public ResponseEntity<Void> vaciarPorUsuario(@PathVariable Long idUsuario) {
        carritoService.vaciarCarrito(idUsuario);
        return ResponseEntity.noContent().build();
    }
}
