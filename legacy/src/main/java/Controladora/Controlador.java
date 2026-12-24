/*
 * Controlador.java
 *
 * Created on 5 de julio de 2006, 12:11 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */
package Controladora;

import Entidad.Asistente;
import Entidad.Tipo_Asistente;
import Logica.BLAsistente;
import Logica.BLConferenciaProgramada;

import java.sql.ResultSet;
import java.util.List;

/**
 * @author kristina
 */
public class Controlador {

    private BLAsistente blas;

    /**
     * Creates a new instance of Controlador
     */
    public Controlador() {
        blas = new BLAsistente();
    }

    public boolean verificarAsistente(String codigo, String pass) {
        return blas.verificarAsistente(codigo, pass);
    }

    public Asistente enviarAsistente(String codigo, String pass) {
        return blas.enviarAsistente(codigo, pass);
    }

    public int registrarUsuario(Asistente asistente) {
        return blas.registrarUsuario(asistente);
    }

    public List<Tipo_Asistente> tipoAsistente() {
        return blas.tipoAsistente();
    }

    public String ultCodigo() {
        return blas.ultCodigo();
    }

    public ResultSet enviarConferencias() {
        return new BLConferenciaProgramada().enviarConferencias();
    }

}
