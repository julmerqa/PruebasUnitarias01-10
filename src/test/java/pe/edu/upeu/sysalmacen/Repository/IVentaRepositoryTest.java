package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.Cliente;
import pe.edu.upeu.sysalmacen.modelo.Usuario;
import pe.edu.upeu.sysalmacen.modelo.Venta;
import pe.edu.upeu.sysalmacen.repositorio.IClienteRepository;
import pe.edu.upeu.sysalmacen.repositorio.IUsuarioRepository;
import pe.edu.upeu.sysalmacen.repositorio.IVentaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IVentaRepositoryTest {
    @Autowired
    private IVentaRepository ventaRepository;
    
    @Autowired
    private IClienteRepository clienteRepository;
    
    @Autowired
    private IUsuarioRepository usuarioRepository;
    
    private static Long ventaId;
    private static String clienteId;
    private static Long usuarioId;

    @BeforeEach
    public void setUp() {
        // Crear cliente
        Cliente cliente = new Cliente();
        cliente.setDniruc("12345678901");
        cliente.setNombres("Cliente Test");
        cliente.setTipoDocumento("DNI");
        cliente.setDireccion("Dirección Test");
        Cliente clienteGuardado = clienteRepository.save(cliente);
        clienteId = clienteGuardado.getDniruc();
        
        // Crear usuario
        Usuario usuario = new Usuario();
        usuario.setUser("vendedor");
        usuario.setClave("$2a$10$ClaveHasheada123456789012345678901234567890");
        usuario.setEstado("ACTIVO");
        Usuario usuarioGuardado = usuarioRepository.save(usuario);
        usuarioId = usuarioGuardado.getIdUsuario();
        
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
    }

    @Test
    @Order(1)
    public void testGuardarVenta() {
        Cliente cliente = clienteRepository.findById(clienteId).orElseThrow();
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        
        Venta nuevaVenta = new Venta();
        nuevaVenta.setPrecioBase(200.0);
        nuevaVenta.setIgv(36.0);
        nuevaVenta.setPrecioTotal(236.0);
        nuevaVenta.setCliente(cliente);
        nuevaVenta.setUsuario(usuario);
        nuevaVenta.setNumDoc("00002");
        nuevaVenta.setFechaGener(LocalDateTime.now());
        nuevaVenta.setSerie("B001");
        nuevaVenta.setTipoDoc("FACTURA");
        
        Venta guardada = ventaRepository.save(nuevaVenta);
        assertNotNull(guardada.getIdVenta());
        assertEquals(200.0, guardada.getPrecioBase());
        assertEquals(36.0, guardada.getIgv());
        assertEquals(236.0, guardada.getPrecioTotal());
        assertEquals("00002", guardada.getNumDoc());
        assertEquals("FACTURA", guardada.getTipoDoc());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<Venta> venta = ventaRepository.findById(ventaId);
        assertTrue(venta.isPresent());
        assertEquals(100.0, venta.get().getPrecioBase());
        assertEquals(18.0, venta.get().getIgv());
        assertEquals(118.0, venta.get().getPrecioTotal());
        assertEquals("00001", venta.get().getNumDoc());
        assertEquals("BOLETA", venta.get().getTipoDoc());
    }

    @Test
    @Order(3)
    public void testActualizarVenta() {
        Venta venta = ventaRepository.findById(ventaId).orElseThrow();
        venta.setPrecioBase(150.0);
        venta.setIgv(27.0);
        venta.setPrecioTotal(177.0);
        venta.setTipoDoc("FACTURA");
        
        Venta actualizada = ventaRepository.save(venta);
        assertEquals(150.0, actualizada.getPrecioBase());
        assertEquals(27.0, actualizada.getIgv());
        assertEquals(177.0, actualizada.getPrecioTotal());
        assertEquals("FACTURA", actualizada.getTipoDoc());
    }

    @Test
    @Order(4)
    public void testListarVentas() {
        List<Venta> ventas = ventaRepository.findAll();
        assertFalse(ventas.isEmpty());
        System.out.println("Total ventas registradas: " + ventas.size());
        for (Venta v : ventas) {
            System.out.println(v.getNumDoc() + "\t" + v.getTipoDoc() + "\t" + 
                             v.getPrecioTotal() + "\t" + v.getFechaGener());
        }
    }

    @Test
    @Order(5)
    public void testEliminarVenta() {
        ventaRepository.deleteById(ventaId);
        Optional<Venta> eliminada = ventaRepository.findById(ventaId);
        assertFalse(eliminada.isPresent(), "La venta debería haber sido eliminada");
    }

    @Test
    @Order(6)
    public void testVentaConRelaciones() {
        Venta venta = ventaRepository.findById(ventaId).orElseThrow();
        
        // Verificar relación con cliente
        assertNotNull(venta.getCliente());
        assertEquals("Cliente Test", venta.getCliente().getNombres());
        assertEquals("12345678901", venta.getCliente().getDniruc());
        
        // Verificar relación con usuario
        assertNotNull(venta.getUsuario());
        assertEquals("vendedor", venta.getUsuario().getUser());
        assertEquals("ACTIVO", venta.getUsuario().getEstado());
    }

    @Test
    @Order(7)
    public void testGuardarVentaConDatosCompletos() {
        Cliente cliente = clienteRepository.findById(clienteId).orElseThrow();
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        
        Venta ventaCompleta = new Venta();
        ventaCompleta.setPrecioBase(500.0);
        ventaCompleta.setIgv(90.0);
        ventaCompleta.setPrecioTotal(590.0);
        ventaCompleta.setCliente(cliente);
        ventaCompleta.setUsuario(usuario);
        ventaCompleta.setNumDoc("00003");
        ventaCompleta.setFechaGener(LocalDateTime.now().minusHours(2));
        ventaCompleta.setSerie("F001");
        ventaCompleta.setTipoDoc("FACTURA");
        
        Venta guardada = ventaRepository.save(ventaCompleta);
        assertNotNull(guardada.getIdVenta());
        assertEquals(500.0, guardada.getPrecioBase());
        assertEquals(590.0, guardada.getPrecioTotal());
        assertEquals("F001", guardada.getSerie());
        assertNotNull(guardada.getFechaGener());
    }
}
