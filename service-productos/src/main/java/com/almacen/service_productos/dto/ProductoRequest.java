package com.almacen.service_productos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoRequest {
    private String codigo;
    private String nombre;
    private String descripcion;
    private String detalle;
    private String marca;
    private Double precio;
    private Double precioAnterior;
    private Integer stock;
    private Integer stockActual;
    private Integer stockCritico;
    private String imagen;
    private LocalDate fechaVencimiento;
    private Long categoriaId;
    private String categoria;
}
