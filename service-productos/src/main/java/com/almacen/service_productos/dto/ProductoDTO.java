package com.almacen.service_productos.dto;

import com.almacen.service_productos.model.Producto;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDTO {
    private Long id;
    private String codigo;
    private String nombre;
    private String descripcion;
    private String marca;
    private double precio;
    private Double precioAnterior;
    private int stock;
    private int stockCritico;
    private String imagen;
    private LocalDate fechaVencimiento;
    private Long categoriaId;
    private String categoria;

    public static ProductoDTO fromEntity(Producto p) {
        return new ProductoDTO(
                p.getId(),
                p.getCodigo() != null && !p.getCodigo().isBlank() ? p.getCodigo() : "PRD" + String.format("%03d", p.getId() != null ? p.getId() : 0),
                p.getNombre(),
                p.getDetalle() != null ? p.getDetalle() : "",
                p.getMarca() != null ? p.getMarca() : "Almacén Cecilia",
                p.getPrecio() != null ? p.getPrecio() : 0.0,
                p.getPrecioAnterior(),
                p.getStockActual() != null ? p.getStockActual() : 0,
                p.getStockCritico() != null ? p.getStockCritico() : 5,
                p.getImagen() != null && !p.getImagen().isBlank() ? p.getImagen() : "/Imagen/sin-imagen.svg",
                p.getFechaVencimiento(),
                p.getCategoria() != null ? p.getCategoria().getId() : null,
                p.getCategoria() != null ? p.getCategoria().getNombre() : "Sin categoría"
        );
    }
}
