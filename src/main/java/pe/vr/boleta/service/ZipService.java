// en qué carpeta vive
package pe.vr.boleta.service;

// trae la etiqueta @Service
import org.springframework.stereotype.Service;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

// Spring crea esta clase por ti
@Service
public class ZipService {

    // recibe el RUC y el número de boleta, y devuelve un texto
    public String nombreArchivo(String ruc, String numeroBoleta) {
            // une las partes con +
            return ruc + "-03-" + numeroBoleta;
    }

    // recibe el nombre y el XML firmado, y devuelve el ZIP en bytes (datos del archivo)
    public byte[] comprimir(String nombre, byte[] xmlFirmado) {
        // espacio en memoria, todavía vacío
        ByteArrayOutputStream memoria = new ByteArrayOutputStream();

                // abre el ZIP; Java lo cierra solo al llegar a la }
        try (ZipOutputStream zip = new ZipOutputStream(memoria)) {

            // crea el archivo dentro del ZIP
            zip.putNextEntry(new ZipEntry(nombre + ".xml"));
            // escribe el XML firmado
            zip.write(xmlFirmado);
            // cierra ese archivo
            zip.closeEntry();

        // si algo falla, avisa con un mensaje claro
        } catch (IOException ex) {
            throw new RuntimeException("Error al crear el ZIP", ex);
        }

        // devuelve lo que se guardó en memoria
        return memoria.toByteArray();
    }

}