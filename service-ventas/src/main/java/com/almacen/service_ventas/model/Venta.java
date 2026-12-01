package com.almacen.service_ventas.model;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.persistence.*;
import java.util.Date;
import java.util.List;

@Entity
@Table(name = "ventas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Venta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idVenta;

    @Column(name = "numero_boleta", length = 40)
    private String numeroBoleta;

    private Long idUsuario;

    @Column(name = "cliente_nombre", length = 120)
    private String clienteNombre;

    @Column(name = "cliente_correo", length = 120)
    private String clienteCorreo;

    @Column(name = "direccion", length = 200)
    private String direccion;

    @Column(name = "comuna", length = 80)
    private String comuna;

    private Date fechaVenta;
    private int totalVenta;
    private String metodoPago;

    @Column(name = "estado", length = 30)
    private String estado;

    @OneToMany(mappedBy = "venta", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Detalle> detalleVentas;
}
