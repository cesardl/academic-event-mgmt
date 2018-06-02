/*
 * DAGeneral.java
 *
 * Created on 4 de julio de 2006, 11:50 PM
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

/**
 *
 * @author kristina
 */
public class DAGeneral {
    
    /** Creates a new instance of DAGeneral */
    protected Connection con; 
    public DAGeneral() {
        con=null;
    }
    public void conectar()
    {
     try 
        {
	/**** Cargamos el driver ****/
	Class.forName("com.mysql.jdbc.Driver");
        /**** Realizamos la conexion ****/
	con = DriverManager.getConnection( "jdbc:mysql://localhost/Eventos_fisi", "root", "REMOVED" );        	
	}
	/**** Excepcion que se dispara si falla la carga del driver ****/
	catch( Exception e ) { 
            System.out.println("Hubo error al leer la Base de Datos Eventos_FISI" + e.getMessage());
            try
            {
		con.close();
            }catch(Exception ex){;}	    
        }/**** Excepci�n que se dispara si falla la conexi�n *****/
    }
    public void desconectar()
    {
     try
     {        
     con.close();
     }catch(SQLException es)
     {;}
    }
}
