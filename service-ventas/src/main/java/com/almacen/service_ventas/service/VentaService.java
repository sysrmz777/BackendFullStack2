package com.almacen.service_ventas.service;

import com.almacen.service_ventas.model.Detalle;
import com.almacen.service_ventas.model.Venta;
import com.almacen.service_ventas.repository.VentaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.Date;
import java.util.List;

@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final RestTemplate restTemplate;

    @Value("${service.productos.url:http://localhost:9003}")
    private String productosUrl;

    @Value("${service.carrito.url:http://localhost:9007}")
    private String carritoUrl;

    public VentaService(VentaRepository ventaRepository, RestTemplate restTemplate) {
        this.ventaRepository = ventaRepository;
        this.restTemplate = restTemplate;
    }

    @Transactional
    public Venta guardarVenta(Venta venta) {
        if (venta.getDetalleVentas() == null || venta.getDetalleVentas().isEmpty()) {
            throw new IllegalArgumentException("La venta debe incluir al menos un producto en el detalle.");
        }

        if (venta.getFechaVenta() == null) {
            venta.setFechaVenta(new Date());
        }
        if (venta.getEstado() == null || venta.getEstado().isBlank()) {
            venta.setEstado("Pagado");
        }
        if (venta.getMetodoPago() == null || venta.getMetodoPago().isBlank()) {
            venta.setMetodoPago("WebPay");
        }
        if (venta.getNumeroBoleta() == null || venta.getNumeroBoleta().isBlank()) {
            venta.setNumeroBoleta("AC-" + String.valueOf(System.currentTimeMillis()).substring(7));
        }

        for (Detalle detalle : venta.getDetalleVentas()) {
            detalle.setVenta(venta);
            if (detalle.getSubTotal() <= 0 && detalle.getPrecioUnitario() > 0 && detalle.getCantidad() > 0) {
                detalle.setSubTotal(detalle.getPrecioUnitario() * detalle.getCantidad());
            }
        }
        int total = venta.getDetalleVentas().stream()
                .mapToInt(Detalle::getSubTotal)
                .sum();
        venta.setTotalVenta(total);

        Venta guardada = ventaRepository.saveAndFlush(venta);

        // 1. Descontar stock en service-productos (db_productos)
        guardada.getDetalleVentas().forEach(this::descontarStock);

        // 2. Vaciar carrito del usuario en service-carrito (db_carrito)
        if (guardada.getIdUsuario() != null) {
            vaciarCarritoUsuario(guardada.getIdUsuario());
        }

        return guardada;
    }

    public Venta actualizar(Long id, Venta ventaActualizada) {
        Venta venta = ventaRepository.findById(id).orElse(null);
        if (venta == null) return null;

        if (ventaActualizada.getMetodoPago() != null && !ventaActualizada.getMetodoPago().isBlank()) {
            venta.setMetodoPago(ventaActualizada.getMetodoPago());
        }
        if (ventaActualizada.getIdUsuario() != null) {
            venta.setIdUsuario(ventaActualizada.getIdUsuario());
        }
        if (ventaActualizada.getEstado() != null && !ventaActualizada.getEstado().isBlank()) {
            venta.setEstado(ventaActualizada.getEstado());
        }
        if (ventaActualizada.getDireccion() != null && !ventaActualizada.getDireccion().isBlank()) {
            venta.setDireccion(ventaActualizada.getDireccion());
        }
        if (ventaActualizada.getComuna() != null && !ventaActualizada.getComuna().isBlank()) {
            venta.setComuna(ventaActualizada.getComuna());
        }
        return ventaRepository.saveAndFlush(venta);
    }

    public List<Venta> listarVentas() {
        return ventaRepository.findAll();
    }

    public Venta buscarPorId(Long id) {
        return ventaRepository.findById(id).orElse(null);
    }

    public void eliminarVenta(Long id) {
        ventaRepository.deleteById(id);
    }

    public List<Venta> buscarPorUsuario(Long idUsuario) {
        return ventaRepository.findByIdUsuario(idUsuario);
    }

    public List<Venta> buscarPorMetodoPago(String metodoPago) {
        return ventaRepository.findByMetodoPago(metodoPago);
    }

    private void descontarStock(Detalle detalle) {
        if (detalle.getIdProducto() == null || detalle.getCantidad() <= 0) {
            return;
        }
        try {
            restTemplate.exchange(
                    productosUrl + "/api/v1/productos/" + detalle.getIdProducto() + "/descontar-stock?cantidad=" + detalle.getCantidad(),
                    HttpMethod.PUT,
                    HttpEntity.EMPTY,
                    Object.class
            );
        } catch (Exception e) {
            System.out.println("Aviso: No se pudo descontar stock en service-productos: " + e.getMessage());
        }
    }

    private void vaciarCarritoUsuario(Long idUsuario) {
        try {
            restTemplate.exchange(
                    carritoUrl + "/api/v1/carrito/usuario/" + idUsuario,
                    HttpMethod.DELETE,
                    HttpEntity.EMPTY,
                    Void.class
            );
        } catch (Exception e) {
            System.out.println("Aviso: No se pudo vaciar el carrito en service-carrito: " + e.getMessage());
        }
    }
}
