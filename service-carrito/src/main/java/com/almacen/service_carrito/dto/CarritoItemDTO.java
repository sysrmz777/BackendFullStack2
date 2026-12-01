package com.almacen.service_carrito.dto;

import com.almacen.service_carrito.model.CarritoItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarritoItemDTO {
    private Long idItem;
    private Long id;          // idProducto (compatibilidad directa con React ItemCarrito/Compra)
    private Long idUsuario;
    private String nombre;
    private double precio;
    private int stock;
    private int cantidad;

    public static CarritoItemDTO fromEntity(CarritoItem item) {
        return new CarritoItemDTO(
                item.getIdItem(),
                item.getIdProducto(),
                item.getIdUsuario(),
                item.getNombreProducto(),
                item.getPrecio() != null ? item.getPrecio() : 0.0,
                item.getStock() != null ? item.getStock() : 0,
                item.getCantidad() != null ? item.getCantidad() : 1
        );
    }
}
