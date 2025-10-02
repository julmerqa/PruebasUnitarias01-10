package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.UnidadMedida;
import pe.edu.upeu.sysalmacen.repositorio.IUnidadMedidaRepository;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IUnidadMedidaRepositoryTest {
    @Autowired
    private IUnidadMedidaRepository unidadMedidaRepository;
    private static Long unidadId;

    @BeforeEach
    public void setUp() {
        UnidadMedida unidadMedida = new UnidadMedida();
        unidadMedida.setNombreMedida("Kilogramo");
        UnidadMedida guardada = unidadMedidaRepository.save(unidadMedida);
        unidadId = guardada.getIdUnidad();
    }

    @Test
    @Order(1)
    public void testGuardarUnidadMedida() {
        UnidadMedida nuevaUnidad = new UnidadMedida();
        nuevaUnidad.setNombreMedida("Litro");
        UnidadMedida guardada = unidadMedidaRepository.save(nuevaUnidad);
        assertNotNull(guardada.getIdUnidad());
        assertEquals("Litro", guardada.getNombreMedida());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<UnidadMedida> unidadMedida = unidadMedidaRepository.findById(unidadId);
        assertTrue(unidadMedida.isPresent());
        assertEquals("Kilogramo", unidadMedida.get().getNombreMedida());
    }

    @Test
    @Order(3)
    public void testActualizarUnidadMedida() {
        UnidadMedida unidadMedida = unidadMedidaRepository.findById(unidadId).orElseThrow();
        unidadMedida.setNombreMedida("Kilogramo (Kg)");
        UnidadMedida actualizada = unidadMedidaRepository.save(unidadMedida);
        assertEquals("Kilogramo (Kg)", actualizada.getNombreMedida());
    }

    @Test
    @Order(4)
    public void testListarUnidadesMedida() {
        List<UnidadMedida> unidadesMedida = unidadMedidaRepository.findAll();
        assertFalse(unidadesMedida.isEmpty());
        System.out.println("Total unidades de medida registradas: " + unidadesMedida.size());
        for (UnidadMedida u : unidadesMedida) {
            System.out.println(u.getNombreMedida() + "\t" + u.getIdUnidad());
        }
    }

    @Test
    @Order(5)
    public void testEliminarUnidadMedida() {
        unidadMedidaRepository.deleteById(unidadId);
        Optional<UnidadMedida> eliminada = unidadMedidaRepository.findById(unidadId);
        assertFalse(eliminada.isPresent(), "La unidad de medida debería haber sido eliminada");
    }

    @Test
    @Order(6)
    public void testGuardarVariasUnidadesMedida() {
        // Crear múltiples unidades de medida
        String[] unidades = {"Metro", "Centímetro", "Gramo", "Mililitro", "Unidad", "Caja", "Docena"};
        
        for (String unidad : unidades) {
            UnidadMedida nuevaUnidad = new UnidadMedida();
            nuevaUnidad.setNombreMedida(unidad);
            UnidadMedida guardada = unidadMedidaRepository.save(nuevaUnidad);
            assertNotNull(guardada.getIdUnidad());
            assertEquals(unidad, guardada.getNombreMedida());
        }
        
        // Verificar que todas se guardaron
        List<UnidadMedida> todasLasUnidades = unidadMedidaRepository.findAll();
        assertTrue(todasLasUnidades.size() >= unidades.length + 1); // +1 por la unidad creada en setUp
    }
}
