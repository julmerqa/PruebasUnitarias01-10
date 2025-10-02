package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.Rol;
import pe.edu.upeu.sysalmacen.modelo.Usuario;
import pe.edu.upeu.sysalmacen.modelo.UsuarioRol;
import pe.edu.upeu.sysalmacen.repositorio.IRolRepository;
import pe.edu.upeu.sysalmacen.repositorio.IUsuarioRepository;
import pe.edu.upeu.sysalmacen.repositorio.IUsuarioRolRepository;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IUsuarioRolRepositoryTest {
    @Autowired
    private IUsuarioRolRepository usuarioRolRepository;
    
    @Autowired
    private IUsuarioRepository usuarioRepository;
    
    @Autowired
    private IRolRepository rolRepository;
    
    private static Usuario usuario;
    private static Rol rolAdmin;
    private static Rol rolUser;

    @BeforeEach
    public void setUp() {
        // Crear usuario
        usuario = new Usuario();
        usuario.setUser("admin_test");
        usuario.setClave("$2a$10$ClaveHasheada123456789012345678901234567890");
        usuario.setEstado("ACTIVO");
        usuario = usuarioRepository.save(usuario);
        
        // Crear rol ADMIN
        rolAdmin = new Rol();
        rolAdmin.setNombre(Rol.RolNombre.ADMIN);
        rolAdmin.setDescripcion("Administrador del sistema");
        rolAdmin = rolRepository.save(rolAdmin);
        
        // Crear rol USER
        rolUser = new Rol();
        rolUser.setNombre(Rol.RolNombre.USER);
        rolUser.setDescripcion("Usuario del sistema");
        rolUser = rolRepository.save(rolUser);
        
        // Crear relación usuario-rol
        UsuarioRol usuarioRol = new UsuarioRol();
        usuarioRol.setUsuario(usuario);
        usuarioRol.setRol(rolAdmin);
        usuarioRolRepository.save(usuarioRol);
    }

    @Test
    @Order(1)
    public void testGuardarUsuarioRol() {
        UsuarioRol nuevoUsuarioRol = new UsuarioRol();
        nuevoUsuarioRol.setUsuario(usuario);
        nuevoUsuarioRol.setRol(rolUser);
        
        UsuarioRol guardado = usuarioRolRepository.save(nuevoUsuarioRol);
        assertNotNull(guardado);
        assertEquals(usuario.getIdUsuario(), guardado.getUsuario().getIdUsuario());
        assertEquals(rolUser.getIdRol(), guardado.getRol().getIdRol());
    }

    @Test
    @Order(2)
    public void testBuscarUsuarioRol() {
        List<UsuarioRol> usuarioRoles = usuarioRolRepository.findAll();
        assertFalse(usuarioRoles.isEmpty());
        
        // Buscar la relación creada en setUp
        Optional<UsuarioRol> usuarioRolEncontrado = usuarioRoles.stream()
            .filter(ur -> ur.getUsuario().getIdUsuario().equals(usuario.getIdUsuario()) 
                       && ur.getRol().getIdRol().equals(rolAdmin.getIdRol()))
            .findFirst();
        
        assertTrue(usuarioRolEncontrado.isPresent());
        assertEquals(usuario.getIdUsuario(), usuarioRolEncontrado.get().getUsuario().getIdUsuario());
        assertEquals(rolAdmin.getIdRol(), usuarioRolEncontrado.get().getRol().getIdRol());
    }

    @Test
    @Order(3)
    public void testListarUsuarioRoles() {
        List<UsuarioRol> usuarioRoles = usuarioRolRepository.findAll();
        assertFalse(usuarioRoles.isEmpty());
        System.out.println("Total relaciones usuario-rol registradas: " + usuarioRoles.size());
        for (UsuarioRol ur : usuarioRoles) {
            System.out.println("Usuario: " + ur.getUsuario().getUser() + 
                             " - Rol: " + ur.getRol().getNombre());
        }
    }

    @Test
    @Order(4)
    public void testEliminarUsuarioRol() {
        List<UsuarioRol> usuarioRolesAntes = usuarioRolRepository.findAll();
        int cantidadAntes = usuarioRolesAntes.size();
        
        // Eliminar la primera relación
        UsuarioRol usuarioRolAEliminar = usuarioRolesAntes.get(0);
        usuarioRolRepository.delete(usuarioRolAEliminar);
        
        List<UsuarioRol> usuarioRolesDespues = usuarioRolRepository.findAll();
        assertEquals(cantidadAntes - 1, usuarioRolesDespues.size());
    }

    @Test
    @Order(5)
    public void testUsuarioConMultiplesRoles() {
        // Crear un nuevo usuario
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUser("multi_rol");
        nuevoUsuario.setClave("$2a$10$ClaveHasheada123456789012345678901234567890");
        nuevoUsuario.setEstado("ACTIVO");
        nuevoUsuario = usuarioRepository.save(nuevoUsuario);
        
        // Asignar rol ADMIN
        UsuarioRol usuarioRolAdmin = new UsuarioRol();
        usuarioRolAdmin.setUsuario(nuevoUsuario);
        usuarioRolAdmin.setRol(rolAdmin);
        usuarioRolRepository.save(usuarioRolAdmin);
        
        // Asignar rol USER
        UsuarioRol usuarioRolUser = new UsuarioRol();
        usuarioRolUser.setUsuario(nuevoUsuario);
        usuarioRolUser.setRol(rolUser);
        usuarioRolRepository.save(usuarioRolUser);
        
        // Verificar que el usuario tiene ambos roles
        Usuario finalNuevoUsuario = nuevoUsuario;
        List<UsuarioRol> rolesDelUsuario = usuarioRolRepository.findAll().stream()
            .filter(ur -> ur.getUsuario().getIdUsuario().equals(finalNuevoUsuario.getIdUsuario()))
            .toList();
        
        assertEquals(2, rolesDelUsuario.size());
        
        boolean tieneRolAdmin = rolesDelUsuario.stream()
            .anyMatch(ur -> ur.getRol().getNombre() == Rol.RolNombre.ADMIN);
        boolean tieneRolUser = rolesDelUsuario.stream()
            .anyMatch(ur -> ur.getRol().getNombre() == Rol.RolNombre.USER);
        
        assertTrue(tieneRolAdmin);
        assertTrue(tieneRolUser);
    }

    @Test
    @Order(6)
    public void testRolConMultiplesUsuarios() {
        // Crear un nuevo usuario
        Usuario nuevoUsuario = new Usuario();
        nuevoUsuario.setUser("usuario_rol_admin");
        nuevoUsuario.setClave("$2a$10$ClaveHasheada123456789012345678901234567890");
        nuevoUsuario.setEstado("ACTIVO");
        nuevoUsuario = usuarioRepository.save(nuevoUsuario);
        
        // Asignar el rol ADMIN al nuevo usuario
        UsuarioRol usuarioRolAdmin = new UsuarioRol();
        usuarioRolAdmin.setUsuario(nuevoUsuario);
        usuarioRolAdmin.setRol(rolAdmin);
        usuarioRolRepository.save(usuarioRolAdmin);
        
        // Verificar que el rol ADMIN tiene múltiples usuarios
        List<UsuarioRol> usuariosConRolAdmin = usuarioRolRepository.findAll().stream()
            .filter(ur -> ur.getRol().getIdRol().equals(rolAdmin.getIdRol()))
            .toList();
        
        assertTrue(usuariosConRolAdmin.size() >= 2);
        
        boolean tieneUsuarioOriginal = usuariosConRolAdmin.stream()
            .anyMatch(ur -> ur.getUsuario().getIdUsuario().equals(usuario.getIdUsuario()));
        Usuario finalNuevoUsuario = nuevoUsuario;
        boolean tieneNuevoUsuario = usuariosConRolAdmin.stream()
            .anyMatch(ur -> ur.getUsuario().getIdUsuario().equals(finalNuevoUsuario.getIdUsuario()));
        
        assertTrue(tieneUsuarioOriginal);
        assertTrue(tieneNuevoUsuario);
    }

    @Test
    @Order(7)
    public void testCrearRolDBA() {
        // Crear rol DBA
        Rol rolDba = new Rol();
        rolDba.setNombre(Rol.RolNombre.DBA);
        rolDba.setDescripcion("Administrador de base de datos");
        rolDba = rolRepository.save(rolDba);
        
        // Asignar rol DBA al usuario
        UsuarioRol usuarioRolDba = new UsuarioRol();
        usuarioRolDba.setUsuario(usuario);
        usuarioRolDba.setRol(rolDba);
        usuarioRolRepository.save(usuarioRolDba);
        
        // Verificar la asignación
        List<UsuarioRol> rolesDelUsuario = usuarioRolRepository.findAll().stream()
            .filter(ur -> ur.getUsuario().getIdUsuario().equals(usuario.getIdUsuario()))
            .toList();
        
        boolean tieneRolDba = rolesDelUsuario.stream()
            .anyMatch(ur -> ur.getRol().getNombre() == Rol.RolNombre.DBA);
        
        assertTrue(tieneRolDba);
    }
}
