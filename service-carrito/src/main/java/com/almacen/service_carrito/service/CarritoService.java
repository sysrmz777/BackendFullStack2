package com.almacen.service_carrito.service;

import com.almacen.service_carrito.dto.CarritoItemDTO;
import com.almacen.service_carrito.dto.CarritoItemRequest;
import com.almacen.service_carrito.model.CarritoItem;
import com.almacen.service_carrito.repository.CarritoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CarritoService {

    private final CarritoRepository carritoRepository;

    public CarritoService(CarritoRepository carritoRepository) {
        this.carritoRepository = carritoRepository;
    }

    public List<CarritoItemDTO> listarPorUsuario(Long idUsuario) {
        return carritoRepository.findByIdUsuarioOrderByIdItemAsc(idUsuario).stream()
                .map(CarritoItemDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional
    public List<CarritoItemDTO> agregarProducto(Long idUsuario, CarritoItemRequest req) {
        if (req.getIdProducto() == null) {
            throw new IllegalArgumentException("El idProducto es obligatorio.");
        }
        int unidades = (req.getCantidad() != null && req.getCantidad() > 0) ? req.getCantidad() : 1;
        int topeStock = (req.getStock() != null && req.getStock() > 0) ? req.getStock() : 999;

        Optional<CarritoItem> existenteOpt = carritoRepository.findByIdUsuarioAndIdProducto(idUsuario, req.getIdProducto());
        if (existenteOpt.isPresent()) {
            CarritoItem item = existenteOpt.get();
            int nuevaCantidad = Math.min(topeStock, item.getCantidad() + unidades);
            item.setCantidad(nuevaCantidad);
            if (req.getPrecio() != null) item.setPrecio(req.getPrecio());
            if (req.getStock() != null) item.setStock(req.getStock());
            if (req.getNombre() != null && !req.getNombre().isBlank()) item.setNombreProducto(req.getNombre().trim());
            item.setFechaActualizacion(new Date());
            carritoRepository.saveAndFlush(item);
        } else {
            CarritoItem nuevo = new CarritoItem();
            nuevo.setIdUsuario(idUsuario);
            nuevo.setIdProducto(req.getIdProducto());
            nuevo.setNombreProducto(req.getNombre() != null && !req.getNombre().isBlank() ? req.getNombre().trim() : "Producto #" + req.getIdProducto());
            nuevo.setPrecio(req.getPrecio() != null ? req.getPrecio() : 0.0);
            nuevo.setStock(topeStock);
            nuevo.setCantidad(Math.min(topeStock, unidades));
            nuevo.setFechaActualizacion(new Date());
            carritoRepository.saveAndFlush(nuevo);
        }
        return listarPorUsuario(idUsuario);
    }

    @Transactional
    public List<CarritoItemDTO> actualizarCantidad(Long idUsuario, Long idProducto, CarritoItemRequest req) {
        CarritoItem item = carritoRepository.findByIdUsuarioAndIdProducto(idUsuario, idProducto)
                .orElseThrow(() -> new IllegalArgumentException("El producto no está en el carrito."));

        int nuevaCantidad;
        if (req.getDelta() != null) {
            nuevaCantidad = item.getCantidad() + req.getDelta();
        } else if (req.getCantidad() != null) {
            nuevaCantidad = req.getCantidad();
        } else {
            nuevaCantidad = item.getCantidad();
        }

        if (nuevaCantidad <= 0) {
            carritoRepository.delete(item);
            carritoRepository.flush();
        } else {
            int tope = (item.getStock() != null && item.getStock() > 0) ? item.getStock() : 999;
            item.setCantidad(Math.min(tope, nuevaCantidad));
            item.setFechaActualizacion(new Date());
            carritoRepository.saveAndFlush(item);
        }
        return listarPorUsuario(idUsuario);
    }

    @Transactional
    public List<CarritoItemDTO> eliminarItem(Long idUsuario, Long idProducto) {
        carritoRepository.deleteByIdUsuarioAndIdProducto(idUsuario, idProducto);
        carritoRepository.flush();
        return listarPorUsuario(idUsuario);
    }

    @Transactional
    public void vaciarCarrito(Long idUsuario) {
        carritoRepository.deleteByIdUsuario(idUsuario);
        carritoRepository.flush();
    }
}
