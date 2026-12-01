package com.almacen.service_ventas.service;

import com.almacen.service_ventas.model.Detalle;
import com.almacen.service_ventas.repository.DetalleRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class DetalleService {

    private final DetalleRepository detalleRepository;

    public DetalleService(DetalleRepository detalleRepository) {
        this.detalleRepository = detalleRepository;
    }

    public List<Detalle> listarTodos() {
        return detalleRepository.findAll();
    }

    public Detalle buscarPorId(Long id) {
        return detalleRepository.findById(id).orElse(null);
    }

    public List<Detalle> buscarPorVenta(Long idVenta) {
        return detalleRepository.findByVentaIdVenta(idVenta);
    }

    public List<Detalle> buscarPorProducto(Long idProducto) {
        return detalleRepository.findByIdProducto(idProducto);
    }

    public void eliminar(Long id) {
        detalleRepository.deleteById(id);
    }
}