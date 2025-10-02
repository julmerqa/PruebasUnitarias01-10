package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.Acceso;
import pe.edu.upeu.sysalmacen.repositorio.IAccesoRepository;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IAccesoRepositoryTest {
    @Autowired
    private IAccesoRepository accesoRepository;
    private static Long accesoId;

    @BeforeEach
    public void setUp() {
        Acceso acceso = new Acceso();
        acceso.setNombre("Dashboard");
        acceso.setUrl("/dashboard");
        acceso.setIcono("fas fa-tachometer-alt");
        Acceso guardado = accesoRepository.save(acceso);
        accesoId = guardado.getIdAcceso();
    }

    @Test
    @Order(1)
    public void testGuardarAcceso() {
        Acceso nuevoAcceso = new Acceso();
        nuevoAcceso.setNombre("Usuarios");
        nuevoAcceso.setUrl("/usuarios");
        nuevoAcceso.setIcono("fas fa-users");
        Acceso guardado = accesoRepository.save(nuevoAcceso);
        assertNotNull(guardado.getIdAcceso());
        assertEquals("Usuarios", guardado.getNombre());
        assertEquals("/usuarios", guardado.getUrl());
        assertEquals("fas fa-users", guardado.getIcono());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<Acceso> acceso = accesoRepository.findById(accesoId);
        assertTrue(acceso.isPresent());
        assertEquals("Dashboard", acceso.get().getNombre());
        assertEquals("/dashboard", acceso.get().getUrl());
        assertEquals("fas fa-tachometer-alt", acceso.get().getIcono());
    }

    @Test
    @Order(3)
    public void testActualizarAcceso() {
        Acceso acceso = accesoRepository.findById(accesoId).orElseThrow();
        acceso.setNombre("Panel Principal");
        acceso.setUrl("/panel");
        acceso.setIcono("fas fa-home");
        Acceso actualizado = accesoRepository.save(acceso);
        assertEquals("Panel Principal", actualizado.getNombre());
        assertEquals("/panel", actualizado.getUrl());
        assertEquals("fas fa-home", actualizado.getIcono());
    }

    @Test
    @Order(4)
    public void testListarAccesos() {
        List<Acceso> accesos = accesoRepository.findAll();
        assertFalse(accesos.isEmpty());
        System.out.println("Total accesos registrados: " + accesos.size());
        for (Acceso a : accesos) {
            System.out.println(a.getNombre() + "\t" + a.getUrl() + "\t" + a.getIcono());
        }
    }

    @Test
    @Order(5)
    public void testEliminarAcceso() {
        accesoRepository.deleteById(accesoId);
        Optional<Acceso> eliminado = accesoRepository.findById(accesoId);
        assertFalse(eliminado.isPresent(), "El acceso debería haber sido eliminado");
    }

    @Test
    @Order(6)
    public void testGuardarVariosAccesos() {
        // Crear múltiples accesos del sistema
        String[][] accesosData = {
            {"Productos", "/productos", "fas fa-box"},
            {"Ventas", "/ventas", "fas fa-shopping-cart"},
            {"Clientes", "/clientes", "fas fa-user-tie"},
            {"Reportes", "/reportes", "fas fa-chart-bar"},
            {"Configuración", "/configuracion", "fas fa-cog"}
        };
        
        for (String[] accesoData : accesosData) {
            Acceso nuevoAcceso = new Acceso();
            nuevoAcceso.setNombre(accesoData[0]);
            nuevoAcceso.setUrl(accesoData[1]);
            nuevoAcceso.setIcono(accesoData[2]);
            Acceso guardado = accesoRepository.save(nuevoAcceso);
            assertNotNull(guardado.getIdAcceso());
            assertEquals(accesoData[0], guardado.getNombre());
            assertEquals(accesoData[1], guardado.getUrl());
            assertEquals(accesoData[2], guardado.getIcono());
        }
        
        // Verificar que todos se guardaron
        List<Acceso> todosLosAccesos = accesoRepository.findAll();
        assertTrue(todosLosAccesos.size() >= accesosData.length + 1); // +1 por el acceso creado en setUp
    }

    @Test
    @Order(7)
    public void testAccesoConUrlLarga() {
        Acceso accesoUrlLarga = new Acceso();
        accesoUrlLarga.setNombre("Gestión Avanzada");
        accesoUrlLarga.setUrl("/admin/gestion-avanzada/configuracion-sistema");
        accesoUrlLarga.setIcono("fas fa-cogs");
        
        Acceso guardado = accesoRepository.save(accesoUrlLarga);
        assertEquals("/admin/gestion-avanzada/configuracion-sistema", guardado.getUrl());
        assertEquals("fas fa-cogs", guardado.getIcono());
    }

    @Test
    @Order(8)
    public void testAccesoConIconoPersonalizado() {
        Acceso accesoPersonalizado = new Acceso();
        accesoPersonalizado.setNombre("Herramientas");
        accesoPersonalizado.setUrl("/herramientas");
        accesoPersonalizado.setIcono("custom-icon-tools");
        
        Acceso guardado = accesoRepository.save(accesoPersonalizado);
        assertEquals("custom-icon-tools", guardado.getIcono());
    }
}
