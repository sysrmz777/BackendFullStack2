package com.almacen.service_carrito.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarritoItemRequest {
    private Long idProducto;
    private String nombre;
    private Double precio;
    private Integer stock;
    private Integer cantidad;
    private Integer delta;
}
