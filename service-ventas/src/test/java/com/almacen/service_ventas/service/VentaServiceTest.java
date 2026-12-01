package com.almacen.service_ventas.service;

import com.almacen.service_ventas.model.Detalle;
import com.almacen.service_ventas.model.Venta;
import com.almacen.service_ventas.repository.VentaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceTest {

    @Mock
    private VentaRepository ventaRepository;

    @Mock
    private RestTemplate restTemplate;

    @InjectMocks
    private VentaService ventaService;

    @Test
    void guardarVentaCalculaSubtotalesYTotalAutomaticamente() {
        Detalle d1 = new Detalle();
        d1.setIdProducto(1L);
        d1.setNombreProducto("Criollitas");
        d1.setCantidad(2);
        d1.setPrecioUnitario(1300);

        Detalle d2 = new Detalle();
        d2.setIdProducto(2L);
        d2.setNombreProducto("Fruna");
        d2.setCantidad(1);
        d2.setPrecioUnitario(800);

        Venta venta = new Venta();
        venta.setIdUsuario(5L);
        venta.setClienteNombre("Laura Fernández");
        venta.setDetalleVentas(List.of(d1, d2));

        when(ventaRepository.saveAndFlush(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta guardada = ventaService.guardarVenta(venta);

        assertEquals(3400, guardada.getTotalVenta());
        assertEquals("Pagado", guardada.getEstado());
        assertNotNull(guardada.getNumeroBoleta());
    }

    @Test
    void actualizarEstadoCambiaEstadoDeVentaExistente() {
        Venta existente = new Venta();
        existente.setIdVenta(1L);
        existente.setEstado("Pagado");

        Venta cambios = new Venta();
        cambios.setEstado("Enviado");

        when(ventaRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(ventaRepository.saveAndFlush(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta actualizada = ventaService.actualizar(1L, cambios);

        assertNotNull(actualizada);
        assertEquals("Enviado", actualizada.getEstado());
    }
}
