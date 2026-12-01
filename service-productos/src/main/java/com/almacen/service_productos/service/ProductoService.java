package com.almacen.service_productos.service;

import com.almacen.service_productos.dto.ProductoDTO;
import com.almacen.service_productos.dto.ProductoRequest;
import com.almacen.service_productos.model.Categoria;
import com.almacen.service_productos.model.Producto;
import com.almacen.service_productos.repository.CategoriaRepository;
import com.almacen.service_productos.repository.ProductoRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final CategoriaRepository categoriaRepository;

    public ProductoService(ProductoRepository productoRepository, CategoriaRepository categoriaRepository) {
        this.productoRepository = productoRepository;
        this.categoriaRepository = categoriaRepository;
    }

    public List<ProductoDTO> listar() {
        return productoRepository.findAll().stream()
                .map(ProductoDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public ProductoDTO buscarPorId(Long id) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + id));
        return ProductoDTO.fromEntity(p);
    }

    public ProductoDTO crear(ProductoRequest req) {
        if (req.getNombre() == null || req.getNombre().isBlank()) {
            throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        }
        if (req.getCodigo() != null && !req.getCodigo().isBlank()
                && productoRepository.existsByCodigoIgnoreCase(req.getCodigo().trim())) {
            throw new IllegalArgumentException("Ya existe un producto con el código " + req.getCodigo());
        }

        Producto p = new Producto();
        aplicarDatos(p, req);
        return ProductoDTO.fromEntity(productoRepository.save(p));
    }

    public ProductoDTO actualizar(Long id, ProductoRequest req) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + id));

        if (req.getCodigo() != null && !req.getCodigo().isBlank()) {
            String nuevoCodigo = req.getCodigo().trim();
            productoRepository.findByCodigoIgnoreCase(nuevoCodigo).ifPresent(otro -> {
                if (!otro.getId().equals(id)) {
                    throw new IllegalArgumentException("Ya existe otro producto con el código " + nuevoCodigo);
                }
            });
        }

        aplicarDatos(p, req);
        return ProductoDTO.fromEntity(productoRepository.save(p));
    }

    public void eliminar(Long id) {
        if (!productoRepository.existsById(id)) {
            throw new IllegalArgumentException("Producto no encontrado con ID: " + id);
        }
        productoRepository.deleteById(id);
    }

    public ProductoDTO descontarStock(Long id, int cantidad) {
        Producto p = productoRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + id));
        int actual = p.getStockActual() != null ? p.getStockActual() : 0;
        p.setStockActual(Math.max(actual - Math.max(cantidad, 0), 0));
        return ProductoDTO.fromEntity(productoRepository.save(p));
    }

    private void aplicarDatos(Producto p, ProductoRequest req) {
        if (req.getCodigo() != null && !req.getCodigo().isBlank()) {
            p.setCodigo(req.getCodigo().trim().toUpperCase());
        }
        if (req.getNombre() != null && !req.getNombre().isBlank()) {
            p.setNombre(req.getNombre().trim());
        }
        String desc = req.getDescripcion() != null ? req.getDescripcion() : req.getDetalle();
        if (desc != null) {
            p.setDetalle(desc.trim());
        }
        if (req.getMarca() != null && !req.getMarca().isBlank()) {
            p.setMarca(req.getMarca().trim());
        } else if (p.getMarca() == null) {
            p.setMarca("Almacén Cecilia");
        }
        if (req.getPrecio() != null) {
            p.setPrecio(req.getPrecio());
        }
        p.setPrecioAnterior(req.getPrecioAnterior());

        Integer stockVal = req.getStock() != null ? req.getStock() : req.getStockActual();
        if (stockVal != null) {
            p.setStockActual(Math.max(stockVal, 0));
        } else if (p.getStockActual() == null) {
            p.setStockActual(0);
        }

        if (req.getStockCritico() != null) {
            p.setStockCritico(Math.max(req.getStockCritico(), 0));
        } else if (p.getStockCritico() == null) {
            p.setStockCritico(5);
        }

        if (req.getImagen() != null && !req.getImagen().isBlank()) {
            p.setImagen(req.getImagen().trim());
        } else if (p.getImagen() == null || p.getImagen().isBlank()) {
            p.setImagen("/Imagen/sin-imagen.svg");
        }

        if (req.getFechaVencimiento() != null) {
            p.setFechaVencimiento(req.getFechaVencimiento());
        }

        Categoria cat = resolverCategoria(req);
        if (cat != null) {
            p.setCategoria(cat);
        }
    }

    private Categoria resolverCategoria(ProductoRequest req) {
        if (req.getCategoriaId() != null) {
            return categoriaRepository.findById(req.getCategoriaId())
                    .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada con ID: " + req.getCategoriaId()));
        }
        if (req.getCategoria() != null && !req.getCategoria().isBlank()) {
            String nombreCat = req.getCategoria().trim();
            return categoriaRepository.findFirstByNombreIgnoreCase(nombreCat)
                    .orElseGet(() -> {
                        Categoria nueva = new Categoria();
                        nueva.setNombre(nombreCat);
                        nueva.setDescripcion("Productos de " + nombreCat);
                        return categoriaRepository.save(nueva);
                    });
        }
        return null;
    }
}
