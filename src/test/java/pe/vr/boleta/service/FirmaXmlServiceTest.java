// carpeta del proyecto donde vive esta clase
package pe.vr.boleta.service;

// ===== HERRAMIENTAS QUE USA =====
import static org.junit.jupiter.api.Assertions.assertTrue;  // exige que algo sea verdadero

import java.io.StringReader;  // lee un texto como si fuera un archivo
import java.nio.file.Files;  // guarda archivos
import java.nio.file.Path;  // ruta de un archivo
import java.security.KeyStore;  // abre el certificado .p12

import javax.xml.crypto.dsig.XMLSignature;  // representa la firma
import javax.xml.crypto.dsig.XMLSignatureFactory;  // fábrica que lee la firma
import javax.xml.crypto.dsig.dom.DOMValidateContext;  // con qué se revisa y qué firma se revisa
import javax.xml.parsers.DocumentBuilderFactory;  // convierte texto en árbol XML

import org.junit.jupiter.api.Test;  // marca un método como prueba
import org.w3c.dom.Document;  // el XML completo en memoria
import org.xml.sax.InputSource;  // entrada que lee el lector de XML

import pe.vr.boleta.model.Boleta;  // tu clase Boleta

class FirmaXmlServiceTest {

    // esto es una prueba: se ejecuta con el comando mvnw test
    @Test
    void firmaLaBoleta() throws Exception {

        // ----- 1. EL CERTIFICADO -----
        // dónde está
        String ruta = "D:/claves/certificado-prueba.p12";
        // trae la contraseña que guardaste en tu PC
        String clave = System.getenv("FIRMA_CLAVE");

        // ----- 2. UNA BOLETA DE PRUEBA -----
        // crea una boleta vacía y le pone número, fecha y total
        Boleta boleta = new Boleta();
        boleta.setNumero("B001-00000005");
        boleta.setFecha("28/12/2026 10:00");
        boleta.setTotal(118.0);

        // ----- 3. CREAR EL XML Y FIRMARLO -----
        // tu servicio arma el XML con los datos del negocio y la boleta
        String xml = new BoletaXmlService("Mi Negocio de Prueba", "20123456789", "Av. Prueba 123, Huancayo").generar(boleta);
        // tu firmador lo firma (aquí usa el archivo que creaste en el 107-5)
        String firmado = new FirmaXmlService(ruta, clave).firmar(xml);

        // ----- 4. GUARDARLO PARA VERLO -----
        // crea el archivo target/boleta-firmada.xml
        Files.writeString(Path.of("target/boleta-firmada.xml"), firmado);

        // ----- 5. BUSCAR LA FIRMA -----
        // prepara el lector de XML, que entienda prefijos (ds, ext)
        DocumentBuilderFactory lector = DocumentBuilderFactory.newInstance();
        lector.setNamespaceAware(true);
        // texto firmado → árbol XML
        Document doc = lector.newDocumentBuilder().parse(new InputSource(new StringReader(firmado)));
        // toma la primera etiqueta Signature (firma); item(0) = la primera
        var firma = doc.getElementsByTagNameNS(XMLSignature.XMLNS, "Signature").item(0);

        // ----- 6. REVISAR QUE VALGA -----
        // abre tu certificado
        KeyStore almacen = KeyStore.getInstance(Path.of(ruta).toFile(), clave.toCharArray());
        // usa su clave pública: con ella se comprueba, no se firma
        var revision = new DOMValidateContext(almacen.getCertificate("boleta").getPublicKey(), firma);
        // si la firma vale, la prueba pasa; si no, sale en rojo

        assertTrue(XMLSignatureFactory.getInstance("DOM")  // 🔧 la herramienta que lee firmas
        .unmarshalXMLSignature(revision)           // 📖 lee tu firma
        .validate(revision));                      // ✅ ¿vale? verdadero o falso

                        // si la firma vale, la prueba pasa; si no, sale en rojo
        assertTrue(XMLSignatureFactory.getInstance("DOM")
                .unmarshalXMLSignature(revision) // 📖 saca la firma del XML y la deja lista para revisar
                .validate(revision));   // ✅ exige que la firma valga
    }
}

        
