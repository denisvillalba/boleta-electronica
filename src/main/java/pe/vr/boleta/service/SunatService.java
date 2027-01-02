package pe.vr.boleta.service;

import org.springframework.stereotype.Service;

import java.util.Base64;

import java.net.URI;
import java.net.http.HttpRequest;

import java.net.http.HttpClient;    // el mensajero: lleva la boleta a la SUNAT
import java.net.http.HttpResponse;  // guarda lo que la SUNAT contesta

@Service
public class SunatService {
    


    // dirección de la SUNAT de prueba
    private static final String URL_BETA =
        "https://e-beta.sunat.gob.pe/ol-ti-itcpfegem-beta/billService";

        
    // usuario y clave de prueba de la SUNAT
    private static final String USUARIO = "20123456789MODDATOS";
    private static final String CLAVE = "moddatos";

    // recibe el ZIP y lo devuelve como texto
    private String aTexto(byte[] zip) {
        return Base64.getEncoder().encodeToString(zip);
    }

        // arma el sobre: cada %s se reemplaza por un dato
    private String mensaje(String nombre, String zipTexto) {
        return """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ser="http://service.sunat.gob.pe">
            
              <soapenv:Header>
                  <wsse:Security xmlns:wsse="http://docs.oasis-open.org/wss/2004/01/oasis-200401-wss-wssecurity-secext-1.0.xsd">
                    <wsse:UsernameToken>
                      <wsse:Username>%s</wsse:Username>
                      <wsse:Password>%s</wsse:Password>
                    </wsse:UsernameToken>
                  </wsse:Security>
              </soapenv:Header>
                       
              <soapenv:Body>
                <ser:sendBill>
                  <fileName>%s.zip</fileName>
                  <contentFile>%s</contentFile>
                </ser:sendBill>
              </soapenv:Body>
            </soapenv:Envelope>
            """.formatted(USUARIO, CLAVE, nombre, zipTexto);
    }

        // recibe el nombre y el ZIP, y los envía a la SUNAT
        public String enviar(String nombre, byte[] zip) throws Exception {
            String zipTexto = aTexto(zip);               // 1. convierte el ZIP en texto
            String sobre = mensaje(nombre, zipTexto);    // 2. arma el mensaje
            HttpRequest pedido = HttpRequest.newBuilder()
                .uri(URI.create(URL_BETA))                                // a dónde va
                .header("Content-Type", "text/xml; charset=utf-8")      // tipo: XML
                .header("SOAPAction", "urn:sendBill")                   // acción: enviar boleta
                .POST(HttpRequest.BodyPublishers.ofString(sobre))      // qué lleva
                .build();
            HttpClient cliente = HttpClient.newHttpClient();
            HttpResponse<String> respuesta = cliente.send(pedido, HttpResponse.BodyHandlers.ofString());
            return respuesta.body();   // 🟢 el texto que contesta la SUNAT                               // por ahora solo lo devuelve
        }
    
    }