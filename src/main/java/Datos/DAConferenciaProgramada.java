/*
 * DAConferenciaProgramada.java
 *
 * Created on 12 de julio de 2006, 09:47 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Datos;
import Entidad.*;
import java.sql.*;

/**
 *
 * @author kristina
 */
public class DAConferenciaProgramada extends DAGeneral{
    
    /** Creates a new instance of DAConferenciaProgramada */
    public DAConferenciaProgramada() {
    }
    public ResultSet enviarConferencias()
    {       
     try
     {
      conectar();
      String selectStatement="select a.ubicacion,p.nombres,p.apellido_pat,"+
      "p.apellido_mat,cp.hora_inicio,cp.hora_fin,cp.dia from ambiente a,ponente p,conferencia_programada cp"+
      " where p.cod_ponente=cp.codigo_ponente and a.cod_ambiente=cp.codigo_ambiente;";
      PreparedStatement prepStmt = con.prepareStatement(selectStatement);      
      ResultSet rs = prepStmt.executeQuery();      
      return rs;
     }
     catch(SQLException es){return null;} 
    }
    
}
