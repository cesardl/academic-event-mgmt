/*
 * BLAsistente.java
 *
 * Created on 5 de julio de 2006, 12:13 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Logica;

import Datos.impl.DAasistente;
import Entidad.Asistente;
import Entidad.Tipo_Asistente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @author kristina
 */
public class BLAsistente {

    private static final Logger LOG = LoggerFactory.getLogger(BLAsistente.class);

    private DAasistente daas;

    /**
     * Creates a new instance of BLAsistente
     */
    public BLAsistente() {
        daas = new DAasistente();
    }

    public boolean verificarAsistente(String codigo, String pass) {
        Asistente asistente = daas.enviarAsistente(codigo, pass);
        if (asistente == null) {
            return false;
        } else {
            LOG.info("Asistente verificado '{}: {} {}'",
                    asistente.getCod_asistente(), asistente.getNombres(), asistente.getApellido_Pat());
            return true;
        }
    }

    public Asistente enviarAsistente(String codigo, String pass) {
        return daas.enviarAsistente(codigo, pass);
    }

    public int registrarUsuario(Asistente asistente) {
        int error = 0;

        if (asistente.getPassword().length() > 20) {
            error = error + 1;
        }

        String cad = asistente.getCorreoElectronico();
        int i = cad.indexOf("@");
        if (i != -1) {
            cad = cad.substring(i + 1);
            if (cad.contains("@")) {
                error = error + 2;
            }
        }

        int dia = 0, mes = 0, anho = 0, band = 0;
        cad = asistente.getFechaNacimiento();
        anho = Integer.parseInt(cad.substring(0, cad.indexOf("-")));
        cad = cad.substring(cad.indexOf("-") + 1);
        mes = Integer.parseInt(cad.substring(0, cad.indexOf("-")));
        cad = cad.substring(cad.indexOf("-") + 1);
        dia = Integer.parseInt(cad);
        if (dia > 31 || mes > 12 || anho < 1930) {
            band = 2;
        }
        if (mes == 2 && dia > 29) {
            band = 2;
        }
        if (mes == 2 && dia == 29 && anho % 4 != 0) {
            band = 2;
        }
        if (dia == 31 && mes != 1 || mes != 3 || mes != 5 || mes != 7 || mes != 8 || mes != 10 || mes != 12) {
            band = 2;
        }
        if (band == 2) {
            LOG.error("Wrong date {}", asistente.getFechaNacimiento());
            error = error + 100;
        }
        if (error == 0) {
            LOG.info("Saving user");
            if (daas.registrarUsuario(asistente)) {
                error = 0;
            } else {
                error = 7;
            }

            /*if (daas.verificaPago(codcuenta, Integer.toString(asistente.getCod_tipo()), "N")) {
                daas.registrarUsuario(asistente);
                daas.actualizarCuenta(codcuenta, Integer.toString(asistente.getCod_tipo()), "S");
                error = 0;
            } else {
                error = 7;
            }*/
        }
        return error;
    }

    public List<Tipo_Asistente> tipoAsistente() {
        List<Tipo_Asistente> tipoAsistentes = daas.tipoAsistente();
        LOG.info("Found {} tipo asistente", tipoAsistentes.size());
        return tipoAsistentes;
    }

    public String ultCodigo() {
        String code = daas.ultCodigo();
        if (code == null) {
            LOG.debug("Code not found");
            return "0";
        } else {
            LOG.debug("Found code {}", code);
            return code;
        }
    }

}
