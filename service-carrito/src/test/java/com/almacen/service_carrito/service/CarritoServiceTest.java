package com.almacen.service_carrito.service;

import com.almacen.service_carrito.dto.CarritoItemDTO;
import com.almacen.service_carrito.dto.CarritoItemRequest;
import com.almacen.service_carrito.model.CarritoItem;
import com.almacen.service_carrito.repository.CarritoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CarritoServiceTest {

    @Mock
    private CarritoRepository carritoRepository;

    @InjectMocks
    private CarritoService carritoService;

    @Test
    void agregarProductoNuevoGuardaEnBaseDeDatos() {
        CarritoItem guardado = new CarritoItem(1L, 5L, 1L, "Criollitas", 1300.0, 40, 2, null);
        when(carritoRepository.findByIdUsuarioAndIdProducto(5L, 1L)).thenReturn(Optional.empty());
        when(carritoRepository.saveAndFlush(any(CarritoItem.class))).thenReturn(guardado);
        when(carritoRepository.findByIdUsuarioOrderByIdItemAsc(5L)).thenReturn(List.of(guardado));

        CarritoItemRequest req = new CarritoItemRequest(1L, "Criollitas", 1300.0, 40, 2, null);
        List<CarritoItemDTO> lista = carritoService.agregarProducto(5L, req);

        assertEquals(1, lista.size());
        assertEquals("Criollitas", lista.get(0).getNombre());
        assertEquals(2, lista.get(0).getCantidad());
        verify(carritoRepository, times(1)).saveAndFlush(any(CarritoItem.class));
    }

    @Test
    void actualizarCantidadACeroEliminaElItem() {
        CarritoItem existente = new CarritoItem(1L, 5L, 1L, "Criollitas", 1300.0, 40, 1, null);
        when(carritoRepository.findByIdUsuarioAndIdProducto(5L, 1L)).thenReturn(Optional.of(existente));
        when(carritoRepository.findByIdUsuarioOrderByIdItemAsc(5L)).thenReturn(List.of());

        CarritoItemRequest req = new CarritoItemRequest();
        req.setDelta(-1);

        List<CarritoItemDTO> lista = carritoService.actualizarCantidad(5L, 1L, req);

        assertTrue(lista.isEmpty());
        verify(carritoRepository, times(1)).delete(existente);
    }
}
