/*
 * Conexion.java
 *
 * Created on 12 de julio de 2006, 10:49 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package conexion;

import Entidad.Ponente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.EventosFISIUtils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;

import static utils.EventosFISIUtils.*;

/**
 * @author kristina
 */
public class Conexion {

    private static final Logger LOG = LoggerFactory.getLogger(Conexion.class);


    java.sql.Statement st;
    ResultSet respuesta;
    private Connection conn;

    public Conexion() {
        try {
            Class.forName(JDBC_Driver);
            LOG.debug("Driver ODBC instanciado");

        } catch (Exception ex) {
            LOG.error(ex.getMessage(), ex);
        }

        try {
            conn = DriverManager.getConnection(DATABASE_URL, USERNAME, PASSWORD);
            LOG.debug("BD de SQL en modo ODBC instalado");
        } catch (Exception ex) {
            LOG.error(ex.getMessage(), ex);
        }
    }

    public ResultSet consultas(String consulta) {
        ResultSet rs = null;
        try {
            st = conn.createStatement();
            rs = st.executeQuery(consulta);
        } catch (SQLException sql) {
            LOG.error("Error al consultar", sql);
        }
        return rs;
    }

    public int operacion(String consulta) {
        int m = 0;
        try {
            st = conn.createStatement();
            m = st.executeUpdate(consulta);
        } catch (SQLException sql) {
            LOG.error("Error al hacer la operacion", sql);
        }
        return m;
    }

    public Ponente buscarPonente(String codigo, String password) {
        String consulta = "SELECT Cod_Ponente,Nombres,Apellido_Pat,Apellido_Mat," +
                "CorreoElectronico,Provincia,Ciudad,Pais,Direccion,Telefono," +
                "Password,FechaNacimiento,Sexo,Institucion,DNI,Cargo " +
                "FROM Ponente " +
                "WHERE Cod_Ponente = '" + codigo + "' and " +
                "Password ='" + password + "'";
        LOG.debug(SQL_LOG_TEMPLATE, consulta);
        Ponente p = null;
        try {
            ResultSet rs = consultas(consulta);
            if (rs.next()) {
                p = new Ponente();
                p.setCodigo_Ponente(rs.getString("Cod_Ponente"));
                p.setNombres(rs.getString("Nombres"));
                p.setApellido_Pat(rs.getString("Apellido_Pat"));
                p.setApellido_Mat(rs.getString("Apellido_Mat"));
                p.setCorreoElectronico(rs.getString("CorreoElectronico"));
                p.setProvincia(rs.getString("Provincia"));
                p.setCiudad(rs.getString("Ciudad"));
                p.setPais(rs.getString("Pais"));
                p.setDireccion(rs.getString("Direccion"));
                p.setTelefono(rs.getString("Telefono"));
                p.setPassword(rs.getString("Password"));
                p.setFechaNacimiento(rs.getDate("FechaNacimiento"));
                p.setSexo(rs.getString("Sexo").charAt(0));
                p.setDNI(rs.getString("DNI"));
                p.setInstitucion(rs.getString("Institucion"));
                p.setCargo(rs.getString("Cargo"));
            }
        } catch (Exception e) {
            LOG.error("Error seleccionando ponente", e);
        }
        return p;
    }

    public int insertarPonente(Ponente p) {
        int m = 0;
        String consulta = "INSERT INTO Ponente (Cod_Ponente,Nombres,Apellido_Pat," +
                "Apellido_Mat,CorreoElectronico,Provincia,Ciudad,Pais,Direccion," +
                "Telefono,Password,FechaNacimiento,Sexo,Institucion,DNI,Cargo) " +
                "VALUES('" + p.getCodigo_Ponente() + "','" + p.getNombres() + "','" +
                p.getApellido_Pat() + "','" + p.getApellido_Mat() + "','" +
                p.getCorreoElectronico() + "','" + p.getProvincia() + "','" +
                p.getCiudad() + "','" + p.getPais() + "','" + p.getDireccion() + "','" +
                p.getTelefono() + "','" + p.getPassword() + "','" + EventosFISIUtils.formatShortDate(p.getFechaNacimiento()) + "','" +
                p.getSexo() + "','" + p.getInstitucion() + "','" + p.getDNI() + "','" +
                p.getCargo() + "')";
        LOG.debug(SQL_LOG_TEMPLATE, consulta);
        try {
            m = operacion(consulta);
        } catch (Exception e) {
            LOG.error("Error insertando nuevo cliente", e);
        }
        return m;
    }

    public int guardarFicheroPonente(Ponente p, String file) {
        String consulta = "UPDATE Ponente " +
                "SET filename ='" + file + "' " +
                "WHERE dni ='" + p.getDNI() + "'";
        LOG.debug(SQL_LOG_TEMPLATE, consulta);
        int m = 0;
        try {
            m = operacion(consulta);
        } catch (Exception e) {
            LOG.error("Error al guardar fichero en la bd", e);
        }
        return m;
    }

}
