package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.*;
import pe.edu.upeu.sysalmacen.repositorio.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IVentaDetalleRepositoryTest {
    @Autowired
    private IVentaDetalleRepository ventaDetalleRepository;
    
    @Autowired
    private IVentaRepository ventaRepository;
    
    @Autowired
    private IProductoRepository productoRepository;
    
    @Autowired
    private IClienteRepository clienteRepository;
    
    @Autowired
    private IUsuarioRepository usuarioRepository;
    
    @Autowired
    private ICategoriaRepository categoriaRepository;
    
    @Autowired
    private IMarcaRepository marcaRepository;
    
    @Autowired
    private IUnidadMedidaRepository unidadMedidaRepository;
    
    private static Long ventaDetalleId;
    private static Long ventaId;
    private static Long productoId;

    @BeforeEach
    public void setUp() {
        // Crear cliente
        Cliente cliente = new Cliente();
        cliente.setDniruc("12345678901");
        cliente.setNombres("Cliente Test");
        cliente.setTipoDocumento("DNI");
        cliente.setDireccion("Dirección Test");
        Cliente clienteGuardado = clienteRepository.save(cliente);
        
        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setUser("vendedor");
        usuario.setClave("$2a$10$ClaveHasheada123456789012345678901234567890");
        usuario.setEstado("ACTIVO");
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        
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
        
        // Crear venta
        Venta venta = new Venta();
        venta.setPrecioBase(100.0);
        venta.setIgv(18.0);
        venta.setPrecioTotal(118.0);
        venta.setCliente(clienteGuardado);
        venta.setUsuario(usuarioGuardado);
        venta.setNumDoc("00001");
        venta.setFechaGener(LocalDateTime.now());
        venta.setSerie("B001");
        venta.setTipoDoc("BOLETA");
        Venta ventaGuardada = ventaRepository.save(venta);
        ventaId = ventaGuardada.getIdVenta();
        
        // Crear detalle de venta
        VentaDetalle ventaDetalle = new VentaDetalle();
        ventaDetalle.setPu(100.0);
        ventaDetalle.setCantidad(2.0);
        ventaDetalle.setDescuento(0.0);
        ventaDetalle.setSubtotal(200.0);
        ventaDetalle.setVenta(ventaGuardada);
        ventaDetalle.setProducto(productoGuardado);
        
        VentaDetalle ventaDetalleGuardado = ventaDetalleRepository.save(ventaDetalle);
        ventaDetalleId = ventaDetalleGuardado.getIdVentaDetalle();
    }

    @Test
    @Order(1)
    public void testGuardarVentaDetalle() {
        Venta venta = ventaRepository.findById(ventaId).orElseThrow();
        Producto producto = productoRepository.findById(productoId).orElseThrow();
        
        VentaDetalle nuevoDetalle = new VentaDetalle();
        nuevoDetalle.setPu(150.0);
        nuevoDetalle.setCantidad(3.0);
        nuevoDetalle.setDescuento(10.0);
        nuevoDetalle.setSubtotal(440.0); // (150 * 3) - 10
        nuevoDetalle.setVenta(venta);
        nuevoDetalle.setProducto(producto);
        
        VentaDetalle guardado = ventaDetalleRepository.save(nuevoDetalle);
        assertNotNull(guardado.getIdVentaDetalle());
        assertEquals(150.0, guardado.getPu());
        assertEquals(3.0, guardado.getCantidad());
        assertEquals(10.0, guardado.getDescuento());
        assertEquals(440.0, guardado.getSubtotal());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<VentaDetalle> ventaDetalle = ventaDetalleRepository.findById(ventaDetalleId);
        assertTrue(ventaDetalle.isPresent());
        assertEquals(100.0, ventaDetalle.get().getPu());
        assertEquals(2.0, ventaDetalle.get().getCantidad());
        assertEquals(0.0, ventaDetalle.get().getDescuento());
        assertEquals(200.0, ventaDetalle.get().getSubtotal());
    }

    @Test
    @Order(3)
    public void testActualizarVentaDetalle() {
        VentaDetalle ventaDetalle = ventaDetalleRepository.findById(ventaDetalleId).orElseThrow();
        ventaDetalle.setPu(120.0);
        ventaDetalle.setCantidad(4.0);
        ventaDetalle.setDescuento(5.0);
        ventaDetalle.setSubtotal(475.0); // (120 * 4) - 5
        
        VentaDetalle actualizado = ventaDetalleRepository.save(ventaDetalle);
        assertEquals(120.0, actualizado.getPu());
        assertEquals(4.0, actualizado.getCantidad());
        assertEquals(5.0, actualizado.getDescuento());
        assertEquals(475.0, actualizado.getSubtotal());
    }

    @Test
    @Order(4)
    public void testListarVentaDetalles() {
        List<VentaDetalle> ventaDetalles = ventaDetalleRepository.findAll();
        assertFalse(ventaDetalles.isEmpty());
        System.out.println("Total detalles de venta registrados: " + ventaDetalles.size());
        for (VentaDetalle vd : ventaDetalles) {
            System.out.println(vd.getPu() + "\t" + vd.getCantidad() + "\t" + 
                             vd.getDescuento() + "\t" + vd.getSubtotal());
        }
    }

    @Test
    @Order(5)
    public void testEliminarVentaDetalle() {
        ventaDetalleRepository.deleteById(ventaDetalleId);
        Optional<VentaDetalle> eliminado = ventaDetalleRepository.findById(ventaDetalleId);
        assertFalse(eliminado.isPresent(), "El detalle de venta debería haber sido eliminado");
    }

    @Test
    @Order(6)
    public void testVentaDetalleConRelaciones() {
        VentaDetalle ventaDetalle = ventaDetalleRepository.findById(ventaDetalleId).orElseThrow();
        
        // Verificar relación con venta
        assertNotNull(ventaDetalle.getVenta());
        assertEquals(ventaId, ventaDetalle.getVenta().getIdVenta());
        assertEquals("00001", ventaDetalle.getVenta().getNumDoc());
        assertEquals("BOLETA", ventaDetalle.getVenta().getTipoDoc());
        
        // Verificar relación con producto
        assertNotNull(ventaDetalle.getProducto());
        assertEquals(productoId, ventaDetalle.getProducto().getIdProducto());
        assertEquals("Producto Test", ventaDetalle.getProducto().getNombre());
    }

    @Test
    @Order(7)
    public void testGuardarVentaDetalleConDescuento() {
        Venta venta = ventaRepository.findById(ventaId).orElseThrow();
        Producto producto = productoRepository.findById(productoId).orElseThrow();
        
        VentaDetalle detalleConDescuento = new VentaDetalle();
        detalleConDescuento.setPu(200.0);
        detalleConDescuento.setCantidad(2.0);
        detalleConDescuento.setDescuento(50.0);
        detalleConDescuento.setSubtotal(350.0); // (200 * 2) - 50
        detalleConDescuento.setVenta(venta);
        detalleConDescuento.setProducto(producto);
        
        VentaDetalle guardado = ventaDetalleRepository.save(detalleConDescuento);
        assertEquals(50.0, guardado.getDescuento());
        assertEquals(350.0, guardado.getSubtotal());
    }

    @Test
    @Order(8)
    public void testGuardarVentaDetalleSinDescuento() {
        Venta venta = ventaRepository.findById(ventaId).orElseThrow();
        Producto producto = productoRepository.findById(productoId).orElseThrow();
        
        VentaDetalle detalleSinDescuento = new VentaDetalle();
        detalleSinDescuento.setPu(75.0);
        detalleSinDescuento.setCantidad(5.0);
        detalleSinDescuento.setDescuento(0.0);
        detalleSinDescuento.setSubtotal(375.0); // 75 * 5
        detalleSinDescuento.setVenta(venta);
        detalleSinDescuento.setProducto(producto);
        
        VentaDetalle guardado = ventaDetalleRepository.save(detalleSinDescuento);
        assertEquals(0.0, guardado.getDescuento());
        assertEquals(375.0, guardado.getSubtotal());
    }
}
