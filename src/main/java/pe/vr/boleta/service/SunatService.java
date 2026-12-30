package pe.vr.boleta.service;

import org.springframework.stereotype.Service;

import java.util.Base64;


@Service
public class SunatService {
    


    // dirección de la SUNAT de prueba
    private static final String URL_BETA =
        "https://e-beta.sunat.gob.pe/ol-ti-itcpfegem-beta/billService";

    // recibe el ZIP y lo devuelve como texto
    private String aTexto(byte[] zip) {
        return Base64.getEncoder().encodeToString(zip);
    }

        // arma el sobre: cada %s se reemplaza por un dato
    private String mensaje(String nombre, String zipTexto) {
        return """
            <soapenv:Envelope xmlns:soapenv="http://schemas.xmlsoap.org/soap/envelope/" xmlns:ser="http://service.sunat.gob.pe">
              <soapenv:Header/>
              <soapenv:Body>
                <ser:sendBill>
                  <fileName>%s.zip</fileName>
                  <contentFile>%s</contentFile>
                </ser:sendBill>
              </soapenv:Body>
            </soapenv:Envelope>
            """.formatted(nombre, zipTexto);
    }
    

    }