package com.almacen.service_productos.config;

import com.almacen.service_productos.model.Categoria;
import com.almacen.service_productos.model.Producto;
import com.almacen.service_productos.repository.CategoriaRepository;
import com.almacen.service_productos.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;

    public DataInitializer(CategoriaRepository categoriaRepository, ProductoRepository productoRepository) {
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
    }

    @Override
    public void run(String... args) {
        if (productoRepository.count() > 0) {
            return;
        }

        Categoria abarrotes = obtenerOCrear("Abarrotes", "Fideos, arroz, galletas y aceite para el hogar");
        Categoria bebidas = obtenerOCrear("Bebidas", "Gaseosas, jugos y aguas minerales");
        Categoria dulces = obtenerOCrear("Dulces", "Caramelos, chocolates y confitería de barrio");
        Categoria helados = obtenerOCrear("Helados", "Helados cremosos para compartir en familia");

        guardar("ABA001", "Criollitas", "Galletas de agua crocantes, ideales para el desayuno o la once.", "McKay", 1300.0, 1500.0, 40, 10, "/Imagen/Criollitas.jpg", abarrotes);
        guardar("DUL001", "Fruna", "Caramelos de fruta masticables, el clásico de toda la vida.", "Fruna", 800.0, null, 60, 15, "/Imagen/fruna.png", dulces);
        guardar("BEB001", "CocaCola", "Bebida gaseosa cola en formato familiar.", "Coca-Cola", 1500.0, null, 8, 10, "/Imagen/Coca.jpg", bebidas);
        guardar("ABA002", "Arroz grado 1 (1 kg)", "Arroz de grano largo, no se pasa ni se pega.", "Tucapel", 1290.0, null, 35, 10, "/Imagen/arroz.jpg", abarrotes);
        guardar("ABA003", "Fideos espagueti (400 g)", "Fideos de sémola de trigo duro, cocción en 9 minutos.", "Carozzi", 990.0, 1190.0, 50, 12, "/Imagen/pastas.jpg", abarrotes);
        guardar("ABA004", "Aceite vegetal (1 L)", "Aceite vegetal para cocinar y freír.", "Chef", 2490.0, null, 22, 8, "/Imagen/aceite.jpg", abarrotes);
        guardar("BEB002", "Agua mineral (1,5 L)", "Agua mineral sin gas.", "Cachantún", 890.0, null, 70, 20, "/Imagen/agua.jpg", bebidas);
        guardar("BEB003", "Jugo en caja (1 L)", "Néctar de durazno en caja, sin azúcar añadida.", "Watts", 790.0, 950.0, 28, 10, "/Imagen/Jugo.jpg", bebidas);
        guardar("HEL001", "Helado de vainilla (1 L)", "Helado cremoso de vainilla para compartir en familia.", "Savory", 2990.0, null, 5, 6, "/Imagen/helado.jpg", helados);
    }

    private Categoria obtenerOCrear(String nombre, String descripcion) {
        return categoriaRepository.findFirstByNombreIgnoreCase(nombre).orElseGet(() -> {
            Categoria c = new Categoria();
            c.setNombre(nombre);
            c.setDescripcion(descripcion);
            return categoriaRepository.save(c);
        });
    }

    private void guardar(String codigo, String nombre, String detalle, String marca,
                         Double precio, Double precioAnterior, int stock, int stockCritico,
                         String imagen, Categoria categoria) {
        Producto p = new Producto();
        p.setCodigo(codigo);
        p.setNombre(nombre);
        p.setDetalle(detalle);
        p.setMarca(marca);
        p.setPrecio(precio);
        p.setPrecioAnterior(precioAnterior);
        p.setStockActual(stock);
        p.setStockCritico(stockCritico);
        p.setImagen(imagen);
        p.setCategoria(categoria);
        productoRepository.save(p);
    }
}
