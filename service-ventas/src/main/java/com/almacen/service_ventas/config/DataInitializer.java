package com.almacen.service_ventas.config;

import com.almacen.service_ventas.model.Detalle;
import com.almacen.service_ventas.model.Venta;
import com.almacen.service_ventas.repository.VentaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private final VentaRepository ventaRepository;

    public DataInitializer(VentaRepository ventaRepository) {
        this.ventaRepository = ventaRepository;
    }

    @Override
    public void run(String... args) {
        if (ventaRepository.count() > 0) {
            return;
        }

        crearVentaDemo("20260701", 5L, "Laura Fernández", "laura.fernandez@gmail.com",
                "Av. Pajaritos 1234", "Maipú", "Pagado", "WebPay",
                List.of(
                        crearDetalle(1L, "Criollitas", 1, 1300),
                        crearDetalle(3L, "CocaCola", 1, 1500)
                ));

        crearVentaDemo("20260702", 6L, "Valentina Guajardo", "vale.guajardo@duoc.cl",
                "Esquina Blanca 501", "Maipú", "Enviado", "Tarjeta de Débito",
                List.of(
                        crearDetalle(4L, "Arroz grado 1 (1 kg)", 2, 1290),
                        crearDetalle(5L, "Fideos espagueti (400 g)", 1, 990)
                ));

        crearVentaDemo("20260705", 7L, "Valeria Peña", "valeria.pena@gmail.com",
                "San Martín 890", "Santiago", "Pendiente", "Transferencia",
                List.of(
                        crearDetalle(1L, "Criollitas", 1, 1300),
                        crearDetalle(2L, "Fruna", 1, 800)
                ));
    }

    private Detalle crearDetalle(Long idProducto, String nombreProducto, int cantidad, int precio) {
        Detalle d = new Detalle();
        d.setIdProducto(idProducto);
        d.setNombreProducto(nombreProducto);
        d.setCantidad(cantidad);
        d.setPrecioUnitario(precio);
        d.setSubTotal(cantidad * precio);
        return d;
    }

    private void crearVentaDemo(String numeroBoleta, Long idUsuario, String cliente, String correo,
                                String direccion, String comuna, String estado, String metodoPago,
                                List<Detalle> detalles) {
        Venta v = new Venta();
        v.setNumeroBoleta(numeroBoleta);
        v.setIdUsuario(idUsuario);
        v.setClienteNombre(cliente);
        v.setClienteCorreo(correo);
        v.setDireccion(direccion);
        v.setComuna(comuna);
        v.setEstado(estado);
        v.setMetodoPago(metodoPago);
        v.setFechaVenta(new Date());

        List<Detalle> lista = new ArrayList<>();
        int total = 0;
        for (Detalle d : detalles) {
            d.setVenta(v);
            total += d.getSubTotal();
            lista.add(d);
        }
        v.setTotalVenta(total);
        v.setDetalleVentas(lista);
        ventaRepository.save(v);
    }
}
