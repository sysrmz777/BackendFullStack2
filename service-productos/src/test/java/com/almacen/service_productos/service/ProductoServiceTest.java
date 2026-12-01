package com.almacen.service_productos.service;

import com.almacen.service_productos.dto.ProductoDTO;
import com.almacen.service_productos.dto.ProductoRequest;
import com.almacen.service_productos.model.Categoria;
import com.almacen.service_productos.model.Producto;
import com.almacen.service_productos.repository.CategoriaRepository;
import com.almacen.service_productos.repository.ProductoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private ProductoService productoService;

    @Test
    void crearProductoGuardaCorrectamenteConCategoria() {
        Categoria cat = new Categoria(1L, "Abarrotes", "Despensa");
        when(productoRepository.existsByCodigoIgnoreCase("ABA010")).thenReturn(false);
        when(categoriaRepository.findFirstByNombreIgnoreCase("Abarrotes")).thenReturn(Optional.of(cat));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> {
            Producto p = inv.getArgument(0);
            p.setId(99L);
            return p;
        });

        ProductoRequest req = new ProductoRequest();
        req.setCodigo("ABA010");
        req.setNombre("Azúcar 1kg");
        req.setPrecio(1200.0);
        req.setStock(25);
        req.setStockCritico(5);
        req.setCategoria("Abarrotes");

        ProductoDTO dto = productoService.crear(req);

        assertEquals(99L, dto.getId());
        assertEquals("ABA010", dto.getCodigo());
        assertEquals("Abarrotes", dto.getCategoria());
        assertEquals(25, dto.getStock());
    }

    @Test
    void descontarStockNuncaBajaDeCero() {
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Criollitas");
        p.setStockActual(3);
        when(productoRepository.findById(1L)).thenReturn(Optional.of(p));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        ProductoDTO dto = productoService.descontarStock(1L, 10);

        assertEquals(0, dto.getStock());
    }
}
