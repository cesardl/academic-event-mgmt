/*
 * DAasistente.java
 *
 * Created on 4 de julio de 2006, 11:47 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Datos;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.lang.ClassNotFoundException;
import java.sql.SQLException;
import java.util.*;
import Entidad.*;
/**
 *
 * @author kristina
 */
public class DAasistente extends DAGeneral{
    
    /** Creates a new instance of DAasistente */
    public DAasistente() {
        
    }
    public boolean verificarAsistente(String codAsistente,String pass)
    {
     try
     {        
     conectar();
     String selectStatement = "select nombres,apellido_pat " + "from asistente where cod_asistente = ? and password=?";
     PreparedStatement prepStmt = con.prepareStatement(selectStatement);
	prepStmt.setString(1, codAsistente);
        prepStmt.setString(2, pass);
	ResultSet rs = prepStmt.executeQuery();
        
        if (rs.next())
	{			
	prepStmt.close();
        desconectar();
        return true;
	}
	else
	{          
	prepStmt.close();
	desconectar();
        return false;
	}
     }catch(SQLException es){return false;}
    }  
    
    public Asistente enviarAsistente(String codAsistente,String pass)
    {
     Asistente asis;   
     try
     {        
     conectar();
     String selectStatement = "select nombres,apellido_pat " + "from asistente where cod_asistente = ? and password=?";
     PreparedStatement prepStmt = con.prepareStatement(selectStatement);
	prepStmt.setString(1, codAsistente);
        prepStmt.setString(2, pass);
	ResultSet rs = prepStmt.executeQuery();
        
        if (rs.next())
	{	
        asis=new Asistente();
        asis.setNombres(rs.getString(1));
        asis.setApellido_Pat(rs.getString(2));
	prepStmt.close();
        desconectar();
        return asis;
	}
	else
	{          
	prepStmt.close();
	desconectar();
        return null;
	}
     }catch(SQLException es){return null;}
    } 
    public boolean registrarUsuario(Asistente A)
    {
     boolean op=false;
     try
     {
      conectar();
      String selectStatement = "insert into asistente(cod_asistente,nombres,apellido_pat,apellido_mat,"+
      "correoelectronico,provincia,ciudad,pais,direccion,telefono,password,"+
      "fechanacimiento,sexo,institucion,dni,cargo,codtipoasistente)"+
      "values(?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?);";
      PreparedStatement prepStmt = con.prepareStatement(selectStatement);
      prepStmt.setString(1,A.getCod_asistente());
      prepStmt.setString(2,A.getNombres());
      prepStmt.setString(3,A.getApellido_Pat());
      prepStmt.setString(4,A.getApellido_Mat());
      prepStmt.setString(5,A.getCorreoElectronico());
      prepStmt.setString(6,A.getProvincia());
      prepStmt.setString(7,A.getCiudad());      
      prepStmt.setString(8,A.getPais());
      prepStmt.setString(9,A.getDireccion());
      prepStmt.setString(10,A.getTelefono());
      prepStmt.setString(11,A.getPassword());
      prepStmt.setString(12,A.getFechaNacimiento());      
      String s=String.valueOf(A.getSexo());
      prepStmt.setString(13,s);
      prepStmt.setString(14,A.getInstitucion());
      prepStmt.setString(15,A.getDNI());
      prepStmt.setString(16,A.getCargo());    
      String cta=Integer.toString(A.getCod_tipo());
      prepStmt.setString(17,cta);    
      int rs = prepStmt.executeUpdate();  
      prepStmt.close();
      desconectar();
      if(rs==1)
      {    
      op=true;    
      return op;
      }
     }
     catch(SQLException es){return false;}
     return op;
    }
    public void actualizarCuenta(String codcuenta,String codtipo,String estado)
    {
     try
     {
      conectar();      
      String selectStatement="Update cuenta_pago set "+
      "estado=? where cod_cuenta=? and codigotipo=?;";      
      PreparedStatement prepStmt = con.prepareStatement(selectStatement);
      prepStmt.setString(1,estado);
      prepStmt.setString(2,codcuenta);
      prepStmt.setString(3,codtipo);      
      ResultSet rs = prepStmt.executeQuery();  
      prepStmt.close();
      desconectar();
     }
     catch(SQLException es)
     {;}
    }
    public boolean verificaPago(String codcuenta,String codtipo,String estado)    
    {
     try
     {
      conectar();
      String selectStatement="select cod_cuenta from cuenta_pago "+
      "where cod_cuenta=? and codigotipo=? and estado=?;";
      PreparedStatement prepStmt = con.prepareStatement(selectStatement);
      prepStmt.setString(1,codcuenta);
      prepStmt.setString(2,codtipo);
      prepStmt.setString(3,estado);
      ResultSet rs = prepStmt.executeQuery();
      if(rs.next())
      {
       prepStmt.close();
       desconectar();
       return true;
      }
      else
      {
       prepStmt.close();
       desconectar();
       return false;
      }      
     }
     catch(SQLException es){return false;}    
    }   
    
    public ResultSet tipoAsistente()
    {
     try
     {
      conectar();
      String selectStatement="select Cod_Tipo_Asis,descripcion from tipo_asistente";
      PreparedStatement prepStmt = con.prepareStatement(selectStatement);      
      ResultSet rs = prepStmt.executeQuery();
      return rs;
     }
     catch(SQLException es){return null;}   
    }
    
    public String ultCodigo()
    {
     try
     {
      conectar();
      String selectStatement="select max(cod_asistente) from asistente;";
      PreparedStatement prepStmt = con.prepareStatement(selectStatement);      
      ResultSet rs = prepStmt.executeQuery();
      String ultcod="";
      if(rs.next())
      {    
       ultcod=rs.getString(1);   
      }      
      return ultcod;
     }
     catch(SQLException es){return null;}   
    }
    
}
