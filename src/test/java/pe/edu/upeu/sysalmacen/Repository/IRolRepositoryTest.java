package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.Rol;
import pe.edu.upeu.sysalmacen.repositorio.IRolRepository;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IRolRepositoryTest {
    @Autowired
    private IRolRepository rolRepository;
    private static Long rolId;

    @BeforeEach
    public void setUp() {
        Rol rol = new Rol();
        rol.setNombre(Rol.RolNombre.ADMIN);
        rol.setDescripcion("Administrador del sistema");
        Rol guardado = rolRepository.save(rol);
        rolId = guardado.getIdRol();
    }

    @Test
    @Order(1)
    public void testGuardarRol() {
        Rol nuevoRol = new Rol();
        nuevoRol.setNombre(Rol.RolNombre.USER);
        nuevoRol.setDescripcion("Usuario del sistema");
        Rol guardado = rolRepository.save(nuevoRol);
        assertNotNull(guardado.getIdRol());
        assertEquals(Rol.RolNombre.USER, guardado.getNombre());
        assertEquals("Usuario del sistema", guardado.getDescripcion());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<Rol> rol = rolRepository.findById(rolId);
        assertTrue(rol.isPresent());
        assertEquals(Rol.RolNombre.ADMIN, rol.get().getNombre());
        assertEquals("Administrador del sistema", rol.get().getDescripcion());
    }

    @Test
    @Order(3)
    public void testBuscarPorNombre() {
        Optional<Rol> rol = rolRepository.findByNombre(Rol.RolNombre.ADMIN);
        assertTrue(rol.isPresent());
        assertEquals(Rol.RolNombre.ADMIN, rol.get().getNombre());
        assertEquals("Administrador del sistema", rol.get().getDescripcion());
    }

    @Test
    @Order(4)
    public void testBuscarPorDescripcion() {
        Optional<Rol> rol = rolRepository.findByDescripcion("Administrador del sistema");
        assertTrue(rol.isPresent());
        assertEquals(Rol.RolNombre.ADMIN, rol.get().getNombre());
        assertEquals("Administrador del sistema", rol.get().getDescripcion());
    }

    @Test
    @Order(5)
    public void testBuscarPorNombreNoExistente() {
        Optional<Rol> rol = rolRepository.findByNombre(Rol.RolNombre.DBA);
        assertFalse(rol.isPresent());
    }

    @Test
    @Order(6)
    public void testBuscarPorDescripcionNoExistente() {
        Optional<Rol> rol = rolRepository.findByDescripcion("Descripción no existente");
        assertFalse(rol.isPresent());
    }

    @Test
    @Order(7)
    public void testActualizarRol() {
        Rol rol = rolRepository.findById(rolId).orElseThrow();
        rol.setDescripcion("Super Administrador del sistema");
        Rol actualizado = rolRepository.save(rol);
        assertEquals("Super Administrador del sistema", actualizado.getDescripcion());
    }

    @Test
    @Order(8)
    public void testListarRoles() {
        List<Rol> roles = rolRepository.findAll();
        assertFalse(roles.isEmpty());
        System.out.println("Total roles registrados: " + roles.size());
        for (Rol r : roles) {
            System.out.println(r.getNombre() + "\t" + r.getDescripcion() + "\t" + r.getIdRol());
        }
    }

    @Test
    @Order(9)
    public void testEliminarRol() {
        rolRepository.deleteById(rolId);
        Optional<Rol> eliminado = rolRepository.findById(rolId);
        assertFalse(eliminado.isPresent(), "El rol debería haber sido eliminado");
    }

    @Test
    @Order(10)
    public void testGuardarTodosLosRoles() {
        // Crear todos los tipos de roles
        Rol rolUser = new Rol();
        rolUser.setNombre(Rol.RolNombre.USER);
        rolUser.setDescripcion("Usuario estándar");
        
        Rol rolDba = new Rol();
        rolDba.setNombre(Rol.RolNombre.DBA);
        rolDba.setDescripcion("Administrador de base de datos");
        
        Rol guardadoUser = rolRepository.save(rolUser);
        Rol guardadoDba = rolRepository.save(rolDba);
        
        assertEquals(Rol.RolNombre.USER, guardadoUser.getNombre());
        assertEquals(Rol.RolNombre.DBA, guardadoDba.getNombre());
        
        // Verificar que se pueden buscar por nombre
        Optional<Rol> rolUserEncontrado = rolRepository.findByNombre(Rol.RolNombre.USER);
        Optional<Rol> rolDbaEncontrado = rolRepository.findByNombre(Rol.RolNombre.DBA);
        
        assertTrue(rolUserEncontrado.isPresent());
        assertTrue(rolDbaEncontrado.isPresent());
    }
}
