/*
 * Controlador.java
 *
 * Created on 5 de julio de 2006, 12:11 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Controladora;
import java.sql.*;
import Logica.*;
import Entidad.*;

/**
 *
 * @author kristina
 */
public class Controlador {
    
    /** Creates a new instance of Controlador */
    public Controlador() {
    }  
    public boolean verificarAsistente(String codigo,String pass)
    {
     BLAsistente blas=new BLAsistente();
     return blas.verificarAsistente(codigo,pass);
    }
    
    public Asistente enviarAsistente(String codigo,String pass)
    {
     BLAsistente blas=new BLAsistente();
     return blas.enviarAsistente(codigo,pass);
    }
    public int registrarUsuario(Asistente A)
    {
     BLAsistente blas=new BLAsistente();
     int error=blas.registrarUsuario(A);     
     return error;
    }
    
    public ResultSet tipoAsistente()
    {
     BLAsistente blas=new BLAsistente();
     return blas.tipoAsistente();
    }
    
    public String ultCodigo()
    {
      BLAsistente blas=new BLAsistente();
      return blas.ultCodigo();
    }
    
    public ResultSet enviarConferencias()
    {
     BLConferenciaProgramada blc=new BLConferenciaProgramada();
     return blc.enviarConferencias();
    }
    
}
