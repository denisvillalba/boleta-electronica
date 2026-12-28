// carpeta del proyecto donde vive esta clase
package pe.vr.boleta.service;

// ===== HERRAMIENTAS QUE USA (import = traer) =====
import java.io.FileInputStream;  // abre un archivo del disco
import java.io.InputStream;  // lee ese archivo por partes
import java.io.StringReader;  // lee un texto como si fuera un archivo
import java.io.StringWriter;  // va escribiendo un texto en memoria
import java.security.KeyStore;  // almacén de claves: el archivo .p12
import java.security.PrivateKey;  // clave privada: con ella se firma
import java.security.cert.X509Certificate;  // certificado: dice quién firma
import java.util.List;  // lista

import javax.xml.crypto.dsig.CanonicalizationMethod;  // forma de ordenar el XML antes de firmar
import javax.xml.crypto.dsig.DigestMethod;  // forma de calcular la huella del XML
import javax.xml.crypto.dsig.Reference;  // qué parte del XML se firma
import javax.xml.crypto.dsig.SignedInfo;  // resumen de lo que se firma
import javax.xml.crypto.dsig.Transform;  // cambio que se aplica antes de firmar
import javax.xml.crypto.dsig.XMLSignatureFactory;  // fábrica que construye la firma
import javax.xml.crypto.dsig.dom.DOMSignContext;  // con qué clave y en qué lugar se firma
import javax.xml.crypto.dsig.keyinfo.KeyInfo;  // datos de quién firma
import javax.xml.crypto.dsig.keyinfo.KeyInfoFactory;  // fábrica de esos datos
import javax.xml.crypto.dsig.spec.C14NMethodParameterSpec;  // opciones para ordenar (no usamos ninguna)
import javax.xml.crypto.dsig.spec.TransformParameterSpec;  // opciones del cambio (no usamos ninguna)
import javax.xml.parsers.DocumentBuilderFactory;  // convierte texto en un árbol XML
import javax.xml.transform.OutputKeys;  // opciones de salida
import javax.xml.transform.Transformer;  // convierte el árbol XML en texto
import javax.xml.transform.TransformerFactory;  // fábrica del anterior
import javax.xml.transform.dom.DOMSource;  // de dónde sale: el árbol XML
import javax.xml.transform.stream.StreamResult;  // a dónde va: el texto

import org.springframework.beans.factory.annotation.Value;  // trae un dato de application.properties
import org.springframework.stereotype.Service;  // marca la clase como servicio de Spring
import org.w3c.dom.Document;  // el XML completo en memoria
import org.w3c.dom.Element;  // una etiqueta del XML
import org.xml.sax.InputSource;  // entrada que lee el lector de XML

// Spring crea esta clase por ti
@Service
public class FirmaXmlService {

    // ===== DATOS FIJOS =====
    // nombre oficial de la caja de la firma
    private static final String NS_EXT =
            "urn:oasis:names:specification:ubl:schema:xsd:CommonExtensionComponents-2";
    // método de firma: RSA con SHA-256
    private static final String RSA_SHA256 =
            "http://www.w3.org/2001/04/xmldsig-more#rsa-sha256";

    // ===== DATOS QUE RECIBE =====
    // dónde está el certificado (D:/claves/...)
    private final String rutaCertificado;
    // su contraseña
    private final String clave;

    // Constructor: Spring le entrega los 2 datos de application.properties
    public FirmaXmlService(@Value("${firma.certificado}") String rutaCertificado,
                           @Value("${firma.clave}") String clave) {
        // guarda la ruta
        this.rutaCertificado = rutaCertificado;
        // guarda la contraseña
        this.clave = clave;
    }

    // ===== LO QUE HACE: recibe el XML sin firma y lo devuelve firmado =====
    public String firmar(String xml) {
        // intenta; si algo falla, salta al catch
        try {

            // ----- 1. ABRIR EL CERTIFICADO -----
            // prepara un almacén tipo .p12
            KeyStore almacen = KeyStore.getInstance("PKCS12");
            // abre el archivo y lo cierra solo
            try (InputStream archivo = new FileInputStream(rutaCertificado)) {
                // lo carga con la contraseña
                almacen.load(archivo, clave.toCharArray());
            }
            // nombre guardado: "boleta"
            String alias = almacen.aliases().nextElement();
            // saca la clave para firmar
            PrivateKey llave = (PrivateKey) almacen.getKey(alias, clave.toCharArray());
            // saca los datos del firmante
            X509Certificate certificado = (X509Certificate) almacen.getCertificate(alias);

            // ----- 2. LEER EL XML DE LA BOLETA -----
            // prepara el lector de XML
            DocumentBuilderFactory lector = DocumentBuilderFactory.newInstance();
            // que entienda prefijos: cac, cbc, ext
            lector.setNamespaceAware(true);
            // texto → árbol XML
            Document doc = lector.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            // toma la etiqueta principal <Invoice> (comprobante)
            Element invoice = doc.getDocumentElement();

            // ----- 3. CREAR LA CAJA DE LA FIRMA -----
            // caja grande
            Element extensiones = doc.createElementNS(NS_EXT, "ext:UBLExtensions");
            // declara el prefijo ext
            extensiones.setAttributeNS("http://www.w3.org/2000/xmlns/", "xmlns:ext", NS_EXT);
            // caja mediana
            Element extension = doc.createElementNS(NS_EXT, "ext:UBLExtension");
            // caja chica: aquí irá la firma
            Element contenido = doc.createElementNS(NS_EXT, "ext:ExtensionContent");
            // mete la chica en la mediana
            extension.appendChild(contenido);
            // mete la mediana en la grande
            extensiones.appendChild(extension);
            // pone la grande al inicio del XML
            invoice.insertBefore(extensiones, invoice.getFirstChild());

            // ----- 4. DECIR QUÉ SE FIRMA -----
            // fábrica de firmas
            XMLSignatureFactory fabrica = XMLSignatureFactory.getInstance("DOM");
            // "" = todo el documento: calcula su huella (SHA-256), sin contar la propia firma
            Reference referencia = fabrica.newReference("",
                    fabrica.newDigestMethod(DigestMethod.SHA256, null),
                    List.of(fabrica.newTransform(Transform.ENVELOPED, (TransformParameterSpec) null)),
                    null, null);
            // junta todo: cómo ordenar el XML, con qué método firmar y qué se firma
            SignedInfo datos = fabrica.newSignedInfo(
                    fabrica.newCanonicalizationMethod(CanonicalizationMethod.INCLUSIVE,
                            (C14NMethodParameterSpec) null),
                    fabrica.newSignatureMethod(RSA_SHA256, null),
                    List.of(referencia));

            // ----- 5. DECIR QUIÉN FIRMA -----
            // fábrica de datos del firmante
            KeyInfoFactory info = fabrica.getKeyInfoFactory();
            // adjunta el certificado
            KeyInfo quienFirma = info.newKeyInfo(List.of(info.newX509Data(List.of(certificado))));

            // ----- 6. FIRMAR -----
            // con qué clave y en qué caja
            DOMSignContext lugar = new DOMSignContext(llave, contenido);
            // las etiquetas de la firma empezarán con ds:
            lugar.setDefaultNamespacePrefix("ds");
            // AQUÍ SE FIRMA
            fabrica.newXMLSignature(datos, quienFirma, null, "SignatureSP", null).sign(lugar);

            // ----- 7. DEVOLVER EL XML FIRMADO -----
            // prepara el convertidor
            Transformer t = TransformerFactory.newInstance().newTransformer();
            // acepta tildes y ñ
            t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            // aquí se escribirá el texto
            StringWriter salida = new StringWriter();
            // árbol XML → texto
            t.transform(new DOMSource(doc), new StreamResult(salida));
            // entrega el XML ya firmado
            return salida.toString();

        // si algo falló
        } catch (Exception e) {
            // avisa cuál fue el error
            throw new RuntimeException("Error al firmar el XML: " + e.getMessage(), e);
        }
    }
}