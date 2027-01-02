package pe.vr.boleta.service;            // 📁 carpeta donde vive

import org.junit.jupiter.api.Test;       // 🏷️ trae la etiqueta @Test

import pe.vr.boleta.model.Boleta;   // 🧾 dice dónde está tu clase Boleta
import pe.vr.boleta.model.DetalleBoleta;
import pe.vr.boleta.model.Boleta;

class SunatServiceTest {

    @Test                                // ▶️ esto se ejecuta como prueba
    void enviaLaBoleta() throws Exception {  // ⚠️ puede fallar: sale a internet
                Boleta boleta = new Boleta();   // 🧾 crea una boleta en blanco
                boleta.setNumero("B001-00000006");   // 🔢 le pone su número
                boleta.setFecha("01/01/2027 19:00");   // 📅 le pone fecha y hora
                DetalleBoleta producto = new DetalleBoleta();   // 🛒 una fila de la boleta, en blanco
                producto.setCodigo("P001");          // 🏷️ código
                producto.setNombre("Vitamina");      // 💊 nombre
                producto.setUnidadMedida("NIU");     // 📏 NIU = unidad, para la SUNAT
                producto.setCantidad(2);             // 🔢 cuántas
                producto.setPrecioUnitario(11.80);   // 💰 precio de una, con IGV  
                producto.calcularSubtotal();        // 🧮 2 × 11.80 = 23.60
                boleta.agregarDetalle(producto);    // 🛒 mete el producto en la boleta   
                boleta.calcularTotal();   // 💰 suma todos los productos: 23.60   
                BoletaXmlService servicioXml = new BoletaXmlService(   // 📄 el que arma el XML
                "Mi Negocio de Prueba", "20123456789", "Av. Prueba 123, Huancayo");   // 🏪 quién vende
                String xml = servicioXml.generar(boleta);              // 🧾 → 📄 convierte la boleta    
                String ruta = "D:/claves/certificado-prueba.p12";   // 📍 dónde está tu certificado
                String clave = System.getenv("FIRMA_CLAVE");        // 🔑 la contraseña guardada en tu PC
                String firmado = new FirmaXmlService(ruta, clave).firmar(xml);   // ✍️ firma el XML 
                ZipService servicioZip = new ZipService();   // 📦 el que comprime
                String nombre = servicioZip.nombreArchivo("20123456789", "B001-00000006");   // 🏷️ arma el nombre
                byte[] zip = servicioZip.comprimir(nombre, firmado.getBytes());   // 📦 mete el XML firmado en el ZIP
                String respuesta = new SunatService().enviar(nombre, zip);   // 🟠 va a la SUNAT y 🟢 vuelve con su respuesta
                System.out.println(respuesta);                               // 👀 la muestra en la terminal         
    }
}