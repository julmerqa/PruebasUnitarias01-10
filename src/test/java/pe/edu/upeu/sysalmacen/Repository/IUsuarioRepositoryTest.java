package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.Usuario;
import pe.edu.upeu.sysalmacen.repositorio.IUsuarioRepository;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IUsuarioRepositoryTest {
    @Autowired
    private IUsuarioRepository usuarioRepository;
    private static Long usuarioId;

    @BeforeEach
    public void setUp() {
        Usuario usuario = new Usuario();
        usuario.setUser("admin");
        usuario.setClave("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi");
        usuario.setEstado("ACTIVO");
        Usuario guardado = usuarioRepository.save(usuario);
        usuarioId = guardado.getIdUsuario();
    }

    @Test
    @Order(1)
    public void testGuardarUsuario() {
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUser("usuario1");
        nuevoUsuario.setClave("$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi");
        nuevoUsuario.setEstado("ACTIVO");
        Usuario guardado = usuarioRepository.save(nuevoUsuario);
        assertNotNull(guardado.getIdUsuario());
        assertEquals("usuario1", guardado.getUser());
        assertEquals("ACTIVO", guardado.getEstado());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<Usuario> usuario = usuarioRepository.findById(usuarioId);
        assertTrue(usuario.isPresent());
        assertEquals("admin", usuario.get().getUser());
        assertEquals("ACTIVO", usuario.get().getEstado());
    }

    @Test
    @Order(3)
    public void testBuscarPorUser() {
        Optional<Usuario> usuario = usuarioRepository.findOneByUser("admin");
        assertTrue(usuario.isPresent());
        assertEquals("admin", usuario.get().getUser());
        assertEquals("ACTIVO", usuario.get().getEstado());
    }

    @Test
    @Order(4)
    public void testBuscarPorUserNoExistente() {
        Optional<Usuario> usuario = usuarioRepository.findOneByUser("usuario_no_existente");
        assertFalse(usuario.isPresent());
    }

    @Test
    @Order(5)
    public void testActualizarUsuario() {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        usuario.setEstado("INACTIVO");
        usuario.setClave("$2a$10$NuevaClaveHasheada123456789012345678901234567890");
        Usuario actualizado = usuarioRepository.save(usuario);
        assertEquals("INACTIVO", actualizado.getEstado());
        assertEquals("$2a$10$NuevaClaveHasheada123456789012345678901234567890", actualizado.getClave());
    }

    @Test
    @Order(6)
    public void testListarUsuarios() {
        List<Usuario> usuarios = usuarioRepository.findAll();
        assertFalse(usuarios.isEmpty());
        System.out.println("Total usuarios registrados: " + usuarios.size());
        for (Usuario u : usuarios) {
            System.out.println(u.getUser() + "\t" + u.getEstado() + "\t" + u.getIdUsuario());
        }
    }

    @Test
    @Order(7)
    public void testEliminarUsuario() {
        usuarioRepository.deleteById(usuarioId);
        Optional<Usuario> eliminado = usuarioRepository.findById(usuarioId);
        assertFalse(eliminado.isPresent(), "El usuario debería haber sido eliminado");
    }

    @Test
    @Order(8)
    public void testGuardarUsuarioConEstadoInactivo() {
        Usuario usuarioInactivo = new Usuario();
        usuarioInactivo.setUser("inactivo");
        usuarioInactivo.setClave("$2a$10$ClaveParaUsuarioInactivo123456789012345678901234567890");
        usuarioInactivo.setEstado("INACTIVO");
        Usuario guardado = usuarioRepository.save(usuarioInactivo);
        assertEquals("inactivo", guardado.getUser());
        assertEquals("INACTIVO", guardado.getEstado());
    }
}
