/*
 * DAasistente.java
 *
 * Created on 4 de julio de 2006, 11:47 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Datos;

import Entidad.Asistente;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import static utils.EventosFISIUtils.SQL_LOG_TEMPLATE;

/**
 * @author kristina
 */
public class DAasistente extends DAGeneral {

    private static final Logger LOG = LoggerFactory.getLogger(DAasistente.class);

    /**
     * Creates a new instance of DAasistente
     */
    public DAasistente() {

    }

    public boolean verificarAsistente(String codAsistente, String pass) {
        try {
            conectar();
            String selectStatement = "select nombres,apellido_pat from asistente where cod_asistente = ? and password=?";
            LOG.debug(SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            prepStmt.setString(1, codAsistente);
            prepStmt.setString(2, pass);
            ResultSet rs = prepStmt.executeQuery();

            if (rs.next()) {
                LOG.info("Asistente verificado {} {}", rs.getString(1), rs.getString(2));
                prepStmt.close();
                desconectar();
                return true;
            } else {
                prepStmt.close();
                desconectar();
                return false;
            }
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
            return false;
        }
    }

    public Asistente enviarAsistente(String codAsistente, String pass) {
        Asistente asis;
        try {
            conectar();
            String selectStatement = "select nombres,apellido_pat " + "from asistente where cod_asistente = ? and password=?";
            LOG.debug(SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            prepStmt.setString(1, codAsistente);
            prepStmt.setString(2, pass);
            ResultSet rs = prepStmt.executeQuery();

            if (rs.next()) {
                asis = new Asistente();
                asis.setNombres(rs.getString(1));
                asis.setApellido_Pat(rs.getString(2));
                prepStmt.close();
                desconectar();
                return asis;
            } else {
                prepStmt.close();
                desconectar();
                return null;
            }
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
            return null;
        }
    }

    public boolean registrarUsuario(Asistente A) {
        boolean op = false;
        try {
            conectar();
            String selectStatement = "insert into asistente(cod_asistente,nombres,apellido_pat,apellido_mat," +
                    "correoelectronico,provincia,ciudad,pais,direccion,telefono,password," +
                    "fechanacimiento,sexo,institucion,dni,cargo,codtipoasistente)" +
                    "values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
            LOG.debug(SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            prepStmt.setString(1, A.getCod_asistente());
            prepStmt.setString(2, A.getNombres());
            prepStmt.setString(3, A.getApellido_Pat());
            prepStmt.setString(4, A.getApellido_Mat());
            prepStmt.setString(5, A.getCorreoElectronico());
            prepStmt.setString(6, A.getProvincia());
            prepStmt.setString(7, A.getCiudad());
            prepStmt.setString(8, A.getPais());
            prepStmt.setString(9, A.getDireccion());
            prepStmt.setString(10, A.getTelefono());
            prepStmt.setString(11, A.getPassword());
            prepStmt.setString(12, A.getFechaNacimiento());
            String s = String.valueOf(A.getSexo());
            prepStmt.setString(13, s);
            prepStmt.setString(14, A.getInstitucion());
            prepStmt.setString(15, A.getDNI());
            prepStmt.setString(16, A.getCargo());
            String cta = Integer.toString(A.getCod_tipo());
            prepStmt.setString(17, cta);
            int rs = prepStmt.executeUpdate();
            prepStmt.close();
            desconectar();
            if (rs == 1) {
                op = true;
                return op;
            }
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
            return false;
        }
        return op;
    }

    public void actualizarCuenta(String codcuenta, String codtipo, String estado) {
        try {
            conectar();
            String selectStatement = "Update cuenta_pago set " +
                    "estado=? where cod_cuenta=? and codigotipo=?;";
            LOG.debug(SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            prepStmt.setString(1, estado);
            prepStmt.setString(2, codcuenta);
            prepStmt.setString(3, codtipo);
            ResultSet rs = prepStmt.executeQuery();
            prepStmt.close();
            desconectar();
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
        }
    }

    public boolean verificaPago(String codcuenta, String codtipo, String estado) {
        try {
            conectar();
            String selectStatement = "select cod_cuenta from cuenta_pago " +
                    "where cod_cuenta=? and codigotipo=? and estado=?;";
            LOG.debug(SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            prepStmt.setString(1, codcuenta);
            prepStmt.setString(2, codtipo);
            prepStmt.setString(3, estado);
            ResultSet rs = prepStmt.executeQuery();
            if (rs.next()) {
                prepStmt.close();
                desconectar();
                return true;
            } else {
                prepStmt.close();
                desconectar();
                return false;
            }
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
            return false;
        }
    }

    public ResultSet tipoAsistente() {
        try {
            conectar();
            String selectStatement = "select Cod_Tipo_Asis,descripcion from tipo_asistente";
            LOG.debug(SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            return prepStmt.executeQuery();
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
            return null;
        }
    }

    public String ultCodigo() {
        try {
            conectar();
            String selectStatement = "select ifnull(max(cod_asistente), 0) from asistente;";
            LOG.debug(SQL_LOG_TEMPLATE, selectStatement);
            PreparedStatement prepStmt = con.prepareStatement(selectStatement);
            ResultSet rs = prepStmt.executeQuery();
            String ultcod = "0";

            if (rs.next()) {
                ultcod = rs.getString(1);
            }
            return ultcod;
        } catch (SQLException es) {
            LOG.error(es.getMessage(), es);
            return null;
        }
    }

}
