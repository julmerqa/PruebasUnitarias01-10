package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.Cliente;
import pe.edu.upeu.sysalmacen.repositorio.IClienteRepository;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IClienteRepositoryTest {
    @Autowired
    private IClienteRepository clienteRepository;
    private static String clienteId;

    @BeforeEach
    public void setUp() {
        Cliente cliente = new Cliente();
        cliente.setDniruc("12345678901");
        cliente.setNombres("Juan Pérez García");
        cliente.setTipoDocumento("DNI");
        cliente.setDireccion("Av. Principal 123");
        cliente.setRepLegal("Juan Pérez García");
        Cliente guardado = clienteRepository.save(cliente);
        clienteId = guardado.getDniruc();
    }

    @Test
    @Order(1)
    public void testGuardarCliente() {
        Cliente nuevoCliente = new Cliente();
        nuevoCliente.setDniruc("98765432109");
        nuevoCliente.setNombres("María López Silva");
        nuevoCliente.setTipoDocumento("DNI");
        nuevoCliente.setDireccion("Calle Secundaria 456");
        Cliente guardado = clienteRepository.save(nuevoCliente);
        assertNotNull(guardado.getDniruc());
        assertEquals("María López Silva", guardado.getNombres());
        assertEquals("DNI", guardado.getTipoDocumento());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<Cliente> cliente = clienteRepository.findById(clienteId);
        assertTrue(cliente.isPresent());
        assertEquals("Juan Pérez García", cliente.get().getNombres());
        assertEquals("12345678901", cliente.get().getDniruc());
    }

    @Test
    @Order(3)
    public void testActualizarCliente() {
        Cliente cliente = clienteRepository.findById(clienteId).orElseThrow();
        cliente.setNombres("Juan Carlos Pérez García");
        cliente.setDireccion("Av. Principal 456");
        Cliente actualizado = clienteRepository.save(cliente);
        assertEquals("Juan Carlos Pérez García", actualizado.getNombres());
        assertEquals("Av. Principal 456", actualizado.getDireccion());
    }

    @Test
    @Order(4)
    public void testListarClientes() {
        List<Cliente> clientes = clienteRepository.findAll();
        assertFalse(clientes.isEmpty());
        System.out.println("Total clientes registrados: " + clientes.size());
        for (Cliente c : clientes) {
            System.out.println(c.getNombres() + "\t" + c.getDniruc() + "\t" + c.getTipoDocumento());
        }
    }

    @Test
    @Order(5)
    public void testEliminarCliente() {
        clienteRepository.deleteById(clienteId);
        Optional<Cliente> eliminado = clienteRepository.findById(clienteId);
        assertFalse(eliminado.isPresent(), "El cliente debería haber sido eliminado");
    }

    @Test
    @Order(6)
    public void testGuardarClienteEmpresa() {
        Cliente clienteEmpresa = new Cliente();
        clienteEmpresa.setDniruc("20123456789");
        clienteEmpresa.setNombres("Empresa ABC S.A.C.");
        clienteEmpresa.setTipoDocumento("RUC");
        clienteEmpresa.setDireccion("Av. Comercial 789");
        clienteEmpresa.setRepLegal("Carlos Administrador");
        Cliente guardado = clienteRepository.save(clienteEmpresa);
        assertEquals("Empresa ABC S.A.C.", guardado.getNombres());
        assertEquals("RUC", guardado.getTipoDocumento());
        assertEquals("Carlos Administrador", guardado.getRepLegal());
    }
}
