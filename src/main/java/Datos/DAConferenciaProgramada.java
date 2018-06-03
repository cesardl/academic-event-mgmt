/*
 * DAConferenciaProgramada.java
 *
 * Created on 12 de julio de 2006, 09:47 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Datos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.EventosFISIUtils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * @author kristina
 */
public class DAConferenciaProgramada extends DAGeneral {

    private static final Logger LOG = LoggerFactory.getLogger(DAConferenciaProgramada.class);

    /**
     * Creates a new instance of DAConferenciaProgramada
     */
    public DAConferenciaProgramada() {
    }

    public ResultSet enviarConferencias() {
        try {
            conectar();
            String selectStatement = "select a.ubicacion,p.nombres,p.apellido_pat," +
                    "p.apellido_mat,cp.hora_inicio,cp.hora_fin,cp.dia from ambiente a,ponente p,conferencia_programada cp" +
                    " where p.cod_ponente=cp.codigo_ponente and a.cod_ambiente=cp.codigo_ambiente;";
            LOG.debug(EventosFISIUtils.SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            return prepStmt.executeQuery();
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
            return null;
        }
    }

}
