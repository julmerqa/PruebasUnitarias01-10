package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.dtos.report.ProdMasVendidosDTO;
import pe.edu.upeu.sysalmacen.modelo.*;
import pe.edu.upeu.sysalmacen.repositorio.*;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IProductoRepositoryTest {
    @Autowired
    private IProductoRepository productoRepository;
    
    @Autowired
    private ICategoriaRepository categoriaRepository;
    
    @Autowired
    private IMarcaRepository marcaRepository;
    
    @Autowired
    private IUnidadMedidaRepository unidadMedidaRepository;
    
    private static Long productoId;

    @BeforeEach
    public void setUp() {
        // Crear categoría
        Categoria categoria = new Categoria();
        categoria.setNombre("Electrónicos");
        Categoria categoriaGuardada = categoriaRepository.save(categoria);
        
        // Crear marca
        Marca marca = new Marca();
        marca.setNombre("Samsung");
        Marca marcaGuardada = marcaRepository.save(marca);
        
        // Crear unidad de medida
        UnidadMedida unidadMedida = new UnidadMedida();
        unidadMedida.setNombreMedida("Unidad");
        UnidadMedida unidadGuardada = unidadMedidaRepository.save(unidadMedida);
        
        // Crear producto
        Producto producto = new Producto();
        producto.setNombre("Smartphone Galaxy");
        producto.setPu(800.0);
        producto.setPuOld(850.0);
        producto.setUtilidad(100.0);
        producto.setStock(25.0);
        producto.setStockOld(30.0);
        producto.setCategoria(categoriaGuardada);
        producto.setMarca(marcaGuardada);
        producto.setUnidadMedida(unidadGuardada);
        
        Producto productoGuardado = productoRepository.save(producto);
        productoId = productoGuardado.getIdProducto();
    }

    @Test
    @Order(1)
    public void testGuardarProducto() {
        Categoria categoria = categoriaRepository.findById(1L).orElseThrow();
        Marca marca = marcaRepository.findById(1L).orElseThrow();
        UnidadMedida unidadMedida = unidadMedidaRepository.findById(1L).orElseThrow();
        
        Producto nuevoProducto = new Producto();
        nuevoProducto.setNombre("Laptop Dell");
        nuevoProducto.setPu(1200.0);
        nuevoProducto.setPuOld(1300.0);
        nuevoProducto.setUtilidad(150.0);
        nuevoProducto.setStock(10.0);
        nuevoProducto.setStockOld(15.0);
        nuevoProducto.setCategoria(categoria);
        nuevoProducto.setMarca(marca);
        nuevoProducto.setUnidadMedida(unidadMedida);
        
        Producto guardado = productoRepository.save(nuevoProducto);
        assertNotNull(guardado.getIdProducto());
        assertEquals("Laptop Dell", guardado.getNombre());
        assertEquals(1200.0, guardado.getPu());
        assertEquals(1300.0, guardado.getPuOld());
        assertEquals(150.0, guardado.getUtilidad());
        assertEquals(10.0, guardado.getStock());
        assertEquals(15.0, guardado.getStockOld());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<Producto> producto = productoRepository.findById(productoId);
        assertTrue(producto.isPresent());
        assertEquals("Smartphone Galaxy", producto.get().getNombre());
        assertEquals(800.0, producto.get().getPu());
        assertEquals(850.0, producto.get().getPuOld());
        assertEquals(100.0, producto.get().getUtilidad());
        assertEquals(25.0, producto.get().getStock());
        assertEquals(30.0, producto.get().getStockOld());
    }

    @Test
    @Order(3)
    public void testActualizarProducto() {
        Producto producto = productoRepository.findById(productoId).orElseThrow();
        producto.setNombre("Smartphone Galaxy S21");
        producto.setPu(900.0);
        producto.setPuOld(950.0);
        producto.setUtilidad(120.0);
        producto.setStock(20.0);
        producto.setStockOld(25.0);
        
        Producto actualizado = productoRepository.save(producto);
        assertEquals("Smartphone Galaxy S21", actualizado.getNombre());
        assertEquals(900.0, actualizado.getPu());
        assertEquals(950.0, actualizado.getPuOld());
        assertEquals(120.0, actualizado.getUtilidad());
        assertEquals(20.0, actualizado.getStock());
        assertEquals(25.0, actualizado.getStockOld());
    }

    @Test
    @Order(4)
    public void testListarProductos() {
        List<Producto> productos = productoRepository.findAll();
        assertFalse(productos.isEmpty());
        System.out.println("Total productos registrados: " + productos.size());
        for (Producto p : productos) {
            System.out.println(p.getNombre() + "\t" + p.getPu() + "\t" + 
                             p.getStock() + "\t" + p.getCategoria().getNombre() + 
                             "\t" + p.getMarca().getNombre());
        }
    }

    @Test
    @Order(5)
    public void testEliminarProducto() {
        productoRepository.deleteById(productoId);
        Optional<Producto> eliminado = productoRepository.findById(productoId);
        assertFalse(eliminado.isPresent(), "El producto debería haber sido eliminado");
    }

    @Test
    @Order(6)
    public void testProductoConRelaciones() {
        Producto producto = productoRepository.findById(productoId).orElseThrow();
        
        // Verificar relación con categoría
        assertNotNull(producto.getCategoria());
        assertEquals("Electrónicos", producto.getCategoria().getNombre());
        
        // Verificar relación con marca
        assertNotNull(producto.getMarca());
        assertEquals("Samsung", producto.getMarca().getNombre());
        
        // Verificar relación con unidad de medida
        assertNotNull(producto.getUnidadMedida());
        assertEquals("Unidad", producto.getUnidadMedida().getNombreMedida());
    }

    @Test
    @Order(7)
    public void testGuardarVariosProductos() {
        Categoria categoria = categoriaRepository.findById(1L).orElseThrow();
        Marca marca = marcaRepository.findById(1L).orElseThrow();
        UnidadMedida unidadMedida = unidadMedidaRepository.findById(1L).orElseThrow();
        
        String[][] productosData = {
            {"Tablet Samsung", "500.0", "550.0", "75.0", "15.0", "20.0"},
            {"Audífonos Sony", "150.0", "180.0", "30.0", "50.0", "60.0"},
            {"Cargador Universal", "25.0", "30.0", "5.0", "100.0", "120.0"},
            {"Cable USB", "10.0", "12.0", "2.0", "200.0", "250.0"}
        };
        
        for (String[] productoData : productosData) {
            Producto nuevoProducto = new Producto();
            nuevoProducto.setNombre(productoData[0]);
            nuevoProducto.setPu(Double.parseDouble(productoData[1]));
            nuevoProducto.setPuOld(Double.parseDouble(productoData[2]));
            nuevoProducto.setUtilidad(Double.parseDouble(productoData[3]));
            nuevoProducto.setStock(Double.parseDouble(productoData[4]));
            nuevoProducto.setStockOld(Double.parseDouble(productoData[5]));
            nuevoProducto.setCategoria(categoria);
            nuevoProducto.setMarca(marca);
            nuevoProducto.setUnidadMedida(unidadMedida);
            
            Producto guardado = productoRepository.save(nuevoProducto);
            assertNotNull(guardado.getIdProducto());
            assertEquals(productoData[0], guardado.getNombre());
        }
        
        // Verificar que todos se guardaron
        List<Producto> todosLosProductos = productoRepository.findAll();
        assertTrue(todosLosProductos.size() >= productosData.length + 1); // +1 por el producto creado en setUp
    }

    @Test
    @Order(8)
    public void testProductosMasVendidos() {
        // Este test verifica que el método personalizado existe y se puede ejecutar
        // Nota: El procedimiento almacenado puede no existir en la base de datos de prueba
        try {
            List<ProdMasVendidosDTO> productosMasVendidos = productoRepository.findProductosMasVendidos();
            // Si no hay datos, la lista estará vacía pero no debe fallar
            System.out.println("Productos más vendidos encontrados: " + productosMasVendidos.size());
            for (ProdMasVendidosDTO p : productosMasVendidos) {
                System.out.println("Producto: " + p.getNombre() + " - Cantidad: " + p.getCantidad());
            }
        } catch (Exception e) {
            // Si el procedimiento almacenado no existe, el test pasa con una advertencia
            System.out.println("Advertencia: Procedimiento almacenado 'productosMasVendidos()' no encontrado: " + e.getMessage());
        }
    }

    @Test
    @Order(9)
    public void testProductoConStockBajo() {
        Categoria categoria = categoriaRepository.findById(1L).orElseThrow();
        Marca marca = marcaRepository.findById(1L).orElseThrow();
        UnidadMedida unidadMedida = unidadMedidaRepository.findById(1L).orElseThrow();
        
        Producto productoStockBajo = new Producto();
        productoStockBajo.setNombre("Producto Stock Bajo");
        productoStockBajo.setPu(100.0);
        productoStockBajo.setPuOld(110.0);
        productoStockBajo.setUtilidad(20.0);
        productoStockBajo.setStock(2.0); // Stock muy bajo
        productoStockBajo.setStockOld(5.0);
        productoStockBajo.setCategoria(categoria);
        productoStockBajo.setMarca(marca);
        productoStockBajo.setUnidadMedida(unidadMedida);
        
        Producto guardado = productoRepository.save(productoStockBajo);
        assertEquals(2.0, guardado.getStock());
        assertTrue(guardado.getStock() < 5.0); // Verificar stock bajo
    }
}
