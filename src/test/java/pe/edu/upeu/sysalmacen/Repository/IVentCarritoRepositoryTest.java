package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.*;
import pe.edu.upeu.sysalmacen.repositorio.*;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IVentCarritoRepositoryTest {
    @Autowired
    private IVentCarritoRepository ventCarritoRepository;
    
    @Autowired
    private IProductoRepository productoRepository;
    
    @Autowired
    private IUsuarioRepository usuarioRepository;
    
    @Autowired
    private ICategoriaRepository categoriaRepository;
    
    @Autowired
    private IMarcaRepository marcaRepository;
    
    @Autowired
    private IUnidadMedidaRepository unidadMedidaRepository;
    
    private static Long carritoId;
    private static Long productoId;
    private static Long usuarioId;

    @BeforeEach
    public void setUp() {
        // Crear categoría
        Categoria categoria = new Categoria();
        categoria.setNombre("Test Categoria");
        Categoria categoriaGuardada = categoriaRepository.save(categoria);
        
        // Crear marca
        Marca marca = new Marca();
        marca.setNombre("Test Marca");
        Marca marcaGuardada = marcaRepository.save(marca);
        
        // Crear unidad de medida
        UnidadMedida unidadMedida = new UnidadMedida();
        unidadMedida.setNombreMedida("Unidad");
        UnidadMedida unidadGuardada = unidadMedidaRepository.save(unidadMedida);
        
        // Crear producto
        Producto producto = new Producto();
        producto.setNombre("Producto Test");
        producto.setPu(100.0);
        producto.setPuOld(100.0);
        producto.setUtilidad(20.0);
        producto.setStock(50.0);
        producto.setStockOld(50.0);
        producto.setCategoria(categoriaGuardada);
        producto.setMarca(marcaGuardada);
        producto.setUnidadMedida(unidadGuardada);
        Producto productoGuardado = productoRepository.save(producto);
        productoId = productoGuardado.getIdProducto();
        
        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setUser("cliente_test");
        usuario.setClave("$2a$10$ClaveHasheada123456789012345678901234567890");
        usuario.setEstado("ACTIVO");
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        usuarioId = usuarioGuardado.getIdUsuario();
        
        // Crear carrito
        VentCarrito carrito = new VentCarrito();
        carrito.setDniruc("12345678901");
        carrito.setProducto(productoGuardado);
        carrito.setNombreProducto("Producto Test");
        carrito.setCantidad(2.0);
        carrito.setPunitario(100.0);
        carrito.setPtotal(200.0);
        carrito.setEstado(1);
        carrito.setUsuario(usuarioGuardado);
        
        VentCarrito carritoGuardado = ventCarritoRepository.save(carrito);
        carritoId = carritoGuardado.getIdCarrito();
    }

    @Test
    @Order(1)
    public void testGuardarVentCarrito() {
        Producto producto = productoRepository.findById(productoId).orElseThrow();
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        
        VentCarrito nuevoCarrito = new VentCarrito();
        nuevoCarrito.setDniruc("98765432109");
        nuevoCarrito.setProducto(producto);
        nuevoCarrito.setNombreProducto("Producto Test 2");
        nuevoCarrito.setCantidad(3.0);
        nuevoCarrito.setPunitario(150.0);
        nuevoCarrito.setPtotal(450.0);
        nuevoCarrito.setEstado(1);
        nuevoCarrito.setUsuario(usuario);
        
        VentCarrito guardado = ventCarritoRepository.save(nuevoCarrito);
        assertNotNull(guardado.getIdCarrito());
        assertEquals("98765432109", guardado.getDniruc());
        assertEquals("Producto Test 2", guardado.getNombreProducto());
        assertEquals(3.0, guardado.getCantidad());
        assertEquals(150.0, guardado.getPunitario());
        assertEquals(450.0, guardado.getPtotal());
        assertEquals(1, guardado.getEstado());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<VentCarrito> carrito = ventCarritoRepository.findById(carritoId);
        assertTrue(carrito.isPresent());
        assertEquals("12345678901", carrito.get().getDniruc());
        assertEquals("Producto Test", carrito.get().getNombreProducto());
        assertEquals(2.0, carrito.get().getCantidad());
        assertEquals(100.0, carrito.get().getPunitario());
        assertEquals(200.0, carrito.get().getPtotal());
        assertEquals(1, carrito.get().getEstado());
    }

    @Test
    @Order(3)
    public void testActualizarVentCarrito() {
        VentCarrito carrito = ventCarritoRepository.findById(carritoId).orElseThrow();
        carrito.setCantidad(5.0);
        carrito.setPunitario(120.0);
        carrito.setPtotal(600.0);
        carrito.setEstado(2); // Estado procesado
        
        VentCarrito actualizado = ventCarritoRepository.save(carrito);
        assertEquals(5.0, actualizado.getCantidad());
        assertEquals(120.0, actualizado.getPunitario());
        assertEquals(600.0, actualizado.getPtotal());
        assertEquals(2, actualizado.getEstado());
    }

    @Test
    @Order(4)
    public void testListarVentCarrito() {
        List<VentCarrito> carritos = ventCarritoRepository.findAll();
        assertFalse(carritos.isEmpty());
        System.out.println("Total elementos en carrito registrados: " + carritos.size());
        for (VentCarrito vc : carritos) {
            System.out.println(vc.getDniruc() + "\t" + vc.getNombreProducto() + "\t" + 
                             vc.getCantidad() + "\t" + vc.getPtotal() + "\t" + vc.getEstado());
        }
    }

    @Test
    @Order(5)
    public void testEliminarVentCarrito() {
        ventCarritoRepository.deleteById(carritoId);
        Optional<VentCarrito> eliminado = ventCarritoRepository.findById(carritoId);
        assertFalse(eliminado.isPresent(), "El elemento del carrito debería haber sido eliminado");
    }

    @Test
    @Order(6)
    public void testVentCarritoConRelaciones() {
        VentCarrito carrito = ventCarritoRepository.findById(carritoId).orElseThrow();
        
        // Verificar relación con producto
        assertNotNull(carrito.getProducto());
        assertEquals("Producto Test", carrito.getProducto().getNombre());
        assertEquals(productoId, carrito.getProducto().getIdProducto());
        
        // Verificar relación con usuario
        assertNotNull(carrito.getUsuario());
        assertEquals("cliente_test", carrito.getUsuario().getUser());
        assertEquals(usuarioId, carrito.getUsuario().getIdUsuario());
    }

    @Test
    @Order(7)
    public void testGuardarVentCarritoConEstadosDiferentes() {
        Producto producto = productoRepository.findById(productoId).orElseThrow();
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        
        // Crear carrito con estado pendiente
        VentCarrito carritoPendiente = new VentCarrito();
        carritoPendiente.setDniruc("11111111111");
        carritoPendiente.setProducto(producto);
        carritoPendiente.setNombreProducto("Producto Pendiente");
        carritoPendiente.setCantidad(1.0);
        carritoPendiente.setPunitario(50.0);
        carritoPendiente.setPtotal(50.0);
        carritoPendiente.setEstado(0); // Pendiente
        carritoPendiente.setUsuario(usuario);
        
        VentCarrito guardadoPendiente = ventCarritoRepository.save(carritoPendiente);
        assertEquals(0, guardadoPendiente.getEstado());
        
        // Crear carrito con estado procesado
        VentCarrito carritoProcesado = new VentCarrito();
        carritoProcesado.setDniruc("22222222222");
        carritoProcesado.setProducto(producto);
        carritoProcesado.setNombreProducto("Producto Procesado");
        carritoProcesado.setCantidad(4.0);
        carritoProcesado.setPunitario(75.0);
        carritoProcesado.setPtotal(300.0);
        carritoProcesado.setEstado(2); // Procesado
        carritoProcesado.setUsuario(usuario);
        
        VentCarrito guardadoProcesado = ventCarritoRepository.save(carritoProcesado);
        assertEquals(2, guardadoProcesado.getEstado());
    }
}
