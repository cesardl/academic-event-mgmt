/*
 * DAGeneral.java
 *
 * Created on 4 de julio de 2006, 11:50 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Datos;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static utils.EventosFISIUtils.*;

/**
 * @author kristina
 */
public class DAGeneral {

    private static final Logger LOG = LoggerFactory.getLogger(DAGeneral.class);

    /**
     * Creates a new instance of DAGeneral
     */
    protected Connection con;

    public DAGeneral() {
        con = null;
    }

    protected void conectar() {
        // Excepcion que se dispara si falla la carga del driver
        try {
            // Cargamos el driver
            Class.forName(JDBC_Driver);
            // Realizamos la conexion
            con = DriverManager.getConnection(DATABASE_URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException | SQLException e) {
            LOG.error("Hubo error al leer la Base de Datos Eventos_FISI {}", e.getMessage(), e);
            try {
                con.close();
            } catch (SQLException ex) {
                LOG.error(ex.getMessage(), ex);
            }
        } // Excepci�n que se dispara si falla la conexi�n
    }

    public void desconectar() {
        try {
            con.close();
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
        }
    }
}
