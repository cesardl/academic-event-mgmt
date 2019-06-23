/*
 * BLConferenciaProgramada.java
 *
 * Created on 12 de julio de 2006, 09:46 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Logica;

import Datos.impl.DAConferenciaProgramada;

import java.sql.ResultSet;

/**
 * @author kristina
 */
public class BLConferenciaProgramada {

    /**
     * Creates a new instance of BLConferenciaProgramada
     */
    public BLConferenciaProgramada() {
    }

    public ResultSet enviarConferencias() {
        DAConferenciaProgramada dac = new DAConferenciaProgramada();
        return dac.enviarConferencias();
    }

}
