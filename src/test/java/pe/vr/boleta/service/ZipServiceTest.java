package pe.vr.boleta.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

class ZipServiceTest {

    // marca este método como prueba
    @Test
    void armaElNombre() {
        // crea el servicio
        ZipService servicio = new ZipService();
        // pide el nombre
        String nombre = servicio.nombreArchivo("20123456789", "B001-00000004");
        // compara: lo esperado, lo que salió
        assertEquals("20123456789-03-B001-00000004", nombre);
    }

    @Test
    void creaElZip() throws Exception {
        ZipService servicio = new ZipService();
        // un XML pequeño, solo para probar
        byte[] xml = "<Invoice/>".getBytes();
        // lo comprime
        byte[] zip = servicio.comprimir("20123456789-03-B001-00000004", xml);
        // lo guarda en la carpeta target
        Files.write(Path.of("target/boleta-prueba.zip"), zip);
    }

}