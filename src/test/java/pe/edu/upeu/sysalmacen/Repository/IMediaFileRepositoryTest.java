package pe.edu.upeu.sysalmacen.Repository;

import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.context.ActiveProfiles;
import pe.edu.upeu.sysalmacen.modelo.MediaFile;
import pe.edu.upeu.sysalmacen.repositorio.IMediaFileRepository;

import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class IMediaFileRepositoryTest {
    @Autowired
    private IMediaFileRepository mediaFileRepository;
    private static Long mediaFileId;

    @BeforeEach
    public void setUp() {
        MediaFile mediaFile = new MediaFile();
        mediaFile.setFileName("test-image.jpg");
        mediaFile.setFileType("image/jpeg");
        mediaFile.setContent("Contenido de prueba para imagen".getBytes());
        MediaFile guardado = mediaFileRepository.save(mediaFile);
        mediaFileId = guardado.getIdFile();
    }

    @Test
    @Order(1)
    public void testGuardarMediaFile() {
        MediaFile nuevoMediaFile = new MediaFile();
        nuevoMediaFile.setFileName("documento.pdf");
        nuevoMediaFile.setFileType("application/pdf");
        nuevoMediaFile.setContent("Contenido de prueba para PDF".getBytes());
        
        MediaFile guardado = mediaFileRepository.save(nuevoMediaFile);
        assertNotNull(guardado.getIdFile());
        assertEquals("documento.pdf", guardado.getFileName());
        assertEquals("application/pdf", guardado.getFileType());
        assertArrayEquals("Contenido de prueba para PDF".getBytes(), guardado.getContent());
    }

    @Test
    @Order(2)
    public void testBuscarPorId() {
        Optional<MediaFile> mediaFile = mediaFileRepository.findById(mediaFileId);
        assertTrue(mediaFile.isPresent());
        assertEquals("test-image.jpg", mediaFile.get().getFileName());
        assertEquals("image/jpeg", mediaFile.get().getFileType());
        assertArrayEquals("Contenido de prueba para imagen".getBytes(), mediaFile.get().getContent());
    }

    @Test
    @Order(3)
    public void testActualizarMediaFile() {
        MediaFile mediaFile = mediaFileRepository.findById(mediaFileId).orElseThrow();
        mediaFile.setFileName("imagen-actualizada.png");
        mediaFile.setFileType("image/png");
        mediaFile.setContent("Nuevo contenido para imagen PNG".getBytes());
        
        MediaFile actualizado = mediaFileRepository.save(mediaFile);
        assertEquals("imagen-actualizada.png", actualizado.getFileName());
        assertEquals("image/png", actualizado.getFileType());
        assertArrayEquals("Nuevo contenido para imagen PNG".getBytes(), actualizado.getContent());
    }

    @Test
    @Order(4)
    public void testListarMediaFiles() {
        List<MediaFile> mediaFiles = mediaFileRepository.findAll();
        assertFalse(mediaFiles.isEmpty());
        System.out.println("Total archivos multimedia registrados: " + mediaFiles.size());
        for (MediaFile mf : mediaFiles) {
            System.out.println(mf.getFileName() + "\t" + mf.getFileType() + "\t" + 
                             mf.getContent().length + " bytes");
        }
    }

    @Test
    @Order(5)
    public void testEliminarMediaFile() {
        mediaFileRepository.deleteById(mediaFileId);
        Optional<MediaFile> eliminado = mediaFileRepository.findById(mediaFileId);
        assertFalse(eliminado.isPresent(), "El archivo multimedia debería haber sido eliminado");
    }

    @Test
    @Order(6)
    public void testGuardarVariosTiposDeArchivos() {
        // Crear diferentes tipos de archivos
        String[][] archivosData = {
            {"video.mp4", "video/mp4"},
            {"audio.mp3", "audio/mpeg"},
            {"excel.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"},
            {"word.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"},
            {"texto.txt", "text/plain"}
        };
        
        for (String[] archivoData : archivosData) {
            MediaFile nuevoMediaFile = new MediaFile();
            nuevoMediaFile.setFileName(archivoData[0]);
            nuevoMediaFile.setFileType(archivoData[1]);
            nuevoMediaFile.setContent(("Contenido de prueba para " + archivoData[0]).getBytes());
            
            MediaFile guardado = mediaFileRepository.save(nuevoMediaFile);
            assertNotNull(guardado.getIdFile());
            assertEquals(archivoData[0], guardado.getFileName());
            assertEquals(archivoData[1], guardado.getFileType());
        }
        
        // Verificar que todos se guardaron
        List<MediaFile> todosLosArchivos = mediaFileRepository.findAll();
        assertTrue(todosLosArchivos.size() >= archivosData.length + 1); // +1 por el archivo creado en setUp
    }

    @Test
    @Order(7)
    public void testMediaFileConContenidoGrande() {
        // Crear un archivo con contenido más grande
        StringBuilder contenidoGrande = new StringBuilder();
        for (int i = 0; i < 1000; i++) {
            contenidoGrande.append("Esta es una línea de contenido de prueba número ").append(i).append("\n");
        }
        
        MediaFile archivoGrande = new MediaFile();
        archivoGrande.setFileName("archivo-grande.txt");
        archivoGrande.setFileType("text/plain");
        archivoGrande.setContent(contenidoGrande.toString().getBytes());
        
        MediaFile guardado = mediaFileRepository.save(archivoGrande);
        assertEquals("archivo-grande.txt", guardado.getFileName());
        assertTrue(guardado.getContent().length > 50000); // Verificar que el contenido es grande
    }

    @Test
    @Order(8)
    public void testMediaFileConNombreLargo() {
        MediaFile archivoNombreLargo = new MediaFile();
        archivoNombreLargo.setFileName("este-es-un-nombre-de-archivo-muy-largo-para-probar-la-funcionalidad.pdf");
        archivoNombreLargo.setFileType("application/pdf");
        archivoNombreLargo.setContent("Contenido de prueba".getBytes());
        
        MediaFile guardado = mediaFileRepository.save(archivoNombreLargo);
        assertEquals("este-es-un-nombre-de-archivo-muy-largo-para-probar-la-funcionalidad.pdf", 
                    guardado.getFileName());
    }

    @Test
    @Order(9)
    public void testMediaFileConContenidoVacio() {
        MediaFile archivoVacio = new MediaFile();
        archivoVacio.setFileName("archivo-vacio.txt");
        archivoVacio.setFileType("text/plain");
        archivoVacio.setContent(new byte[0]); // Contenido vacío
        
        MediaFile guardado = mediaFileRepository.save(archivoVacio);
        assertEquals(0, guardado.getContent().length);
        assertArrayEquals(new byte[0], guardado.getContent());
    }
}
