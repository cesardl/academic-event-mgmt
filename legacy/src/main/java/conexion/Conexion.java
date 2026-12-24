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

import java.sql.*;

import static utils.EventosFISIUtils.*;

/**
 * @author kristina
 */
public class Conexion {

    private static final Logger LOG = LoggerFactory.getLogger(Conexion.class);

    private Connection conn;

    public Conexion() {
        try {
            Class.forName(JDBC_Driver);
            LOG.debug("Driver ODBC instanciado");
            conn = DriverManager.getConnection(DATABASE_URL, USERNAME, PASSWORD);
            LOG.debug("BD de SQL en modo ODBC instalado");
        } catch (ClassNotFoundException | SQLException ex) {
            LOG.error(ex.getMessage(), ex);
        }
    }

    private ResultSet consultas(PreparedStatement ps) {
        ResultSet rs = null;
        try {
            rs = ps.executeQuery();
        } catch (SQLException sql) {
            LOG.error("Error al consultar", sql);
        }
        return rs;
    }

    private int operacion(PreparedStatement ps) {
        int m = 0;
        try {
            m = ps.executeUpdate();
        } catch (SQLException sql) {
            LOG.error("Error al hacer la operacion", sql);
        }
        return m;
    }

    public Ponente buscarPonente(String codigo, String password) {
        String consulta = "SELECT Cod_Ponente,Nombres,Apellido_Pat,Apellido_Mat," +
                "CorreoElectronico,Provincia,Ciudad,Pais,Direccion,Telefono," +
                "Password,FechaNacimiento,Sexo,Institucion,DNI,Cargo " +
                "FROM Ponente WHERE Cod_Ponente = ? and Password = ?";
        LOG.debug(SQL_LOG_TEMPLATE, consulta);
        Ponente p = null;
        try {
            PreparedStatement ps = conn.prepareStatement(consulta);
            ps.setString(1, codigo);
            ps.setString(2, password);
            ResultSet rs = consultas(ps);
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
                p.setFechaNacimiento(rs.getDate("FechaNacimiento").toLocalDate());
                p.setSexo(rs.getString("Sexo").charAt(0));
                p.setDNI(rs.getString("DNI"));
                p.setInstitucion(rs.getString("Institucion"));
                p.setCargo(rs.getString("Cargo"));
            }
        } catch (SQLException e) {
            LOG.error("Error seleccionando ponente", e);
        }
        return p;
    }

    public int insertarPonente(Ponente p) {
        int m = 0;
        String consulta = "INSERT INTO Ponente (Cod_Ponente,Nombres,Apellido_Pat," +
                "Apellido_Mat,CorreoElectronico,Provincia,Ciudad,Pais,Direccion," +
                "Telefono,Password,FechaNacimiento,Sexo,Institucion,DNI,Cargo) " +
                "VALUES(? ,? ,? ,? ,? , ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        LOG.debug(SQL_LOG_TEMPLATE, consulta);
        try {
            PreparedStatement ps = conn.prepareStatement(consulta);
            ps.setString(1, p.getCodigo_Ponente());
            ps.setString(2, p.getNombres());
            ps.setString(3, p.getApellido_Pat());
            ps.setString(4, p.getApellido_Mat());
            ps.setString(5, p.getCorreoElectronico());
            ps.setString(6, p.getProvincia());
            ps.setString(7, p.getCiudad());
            ps.setString(8, p.getPais());
            ps.setString(9, p.getDireccion());
            ps.setString(10, p.getTelefono());
            ps.setString(11, p.getPassword());
            ps.setDate(12, Date.valueOf(p.getFechaNacimiento()));
            ps.setString(13, String.valueOf(p.getSexo()));
            ps.setString(14, p.getInstitucion());
            ps.setString(15, p.getDNI());
            ps.setString(16, p.getCargo());

            m = operacion(ps);
        } catch (SQLException e) {
            LOG.error("Error insertando nuevo cliente", e);
        }
        return m;
    }

    public int guardarFicheroPonente(Ponente p, String file) {
        String consulta = "UPDATE Ponente SET filename = ? WHERE dni = ?";
        LOG.debug(SQL_LOG_TEMPLATE, consulta);
        int m = 0;
        try {
            PreparedStatement ps = conn.prepareStatement(consulta);
            ps.setString(1, file);
            ps.setString(2, p.getDNI());
            m = operacion(ps);
        } catch (SQLException e) {
            LOG.error("Error al guardar fichero en la bd", e);
        }
        return m;
    }

}
