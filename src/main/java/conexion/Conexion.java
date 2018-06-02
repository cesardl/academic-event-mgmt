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
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 *
 * @author kristina
 */
public class Conexion {
    
    private String JDBC_Driver = "com.mysql.jdbc.Driver";
    private String DATABASE_URL = "jdbc:mysql://localhost:3306/Eventos_Fisi?zeroDateTimeBehavior=convertToNull";
    private String username = "travis";
    private String password = "";
    
    
    java.sql.Statement st;
    ResultSet respuesta;
    private Connection conn;
    
    public Conexion() {
        try {
            Class.forName(JDBC_Driver);
            System.out.println("Driver ODBC instanciado");
             
        } 
        catch (Exception ex) {
          
            ex.getMessage();
        }
        
        try{
            conn = DriverManager.getConnection(DATABASE_URL, username, password);
            System.out.println("BD de SQL en modo ODBC instalado");
        }
        catch(Exception ex){
            ex.getMessage();
        }
    }
    
    public ResultSet consultas(String consulta){
        ResultSet rs = null;
        try{
            st = conn.createStatement();
            rs = st.executeQuery(consulta);
        }
        catch(SQLException sql){
            sql.printStackTrace();
            System.out.println("Error al consultar");
        }
        return rs;
    }
    
    public int operacion(String consulta){
        int m=0;
        try{
            st = conn.createStatement();
            m = st.executeUpdate(consulta);
        }
        catch(SQLException sql){
            sql.printStackTrace();
            System.out.println("Error al hacer la operacion");
        }
        return m;
    }
    
    public Ponente buscarPonente(String codigo, String password){
        String consulta = "SELECT Cod_Ponente,Nombres,Apellido_Pat,Apellido_Mat,"+
                "CorreoElectronico,Provincia,Ciudad,Pais,Direccion,Telefono," +
                "Password,FechaNacimiento,Sexo,Institucion,DNI,Cargo " +
                "FROM Ponente " +
                "WHERE Cod_Ponente = '"+codigo+"' and " +
                "Password ='"+password+"'";
        Ponente p = null;
        try{
            ResultSet rs = consultas(consulta);
            if(rs.next()){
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
                p.setFechaNacimiento(rs.getString("FechaNacimiento"));
                p.setSexo(rs.getString("Sexo").charAt(0));
                p.setDNI(rs.getString("DNI"));
                p.setInstitucion(rs.getString("Institucion"));
                p.setCargo(rs.getString("Cargo"));
            }
        }
        catch(Exception e){
            System.out.println("Error seleccionando ponente");
            e.printStackTrace();
        }
        return p;
    }
    
    public int insertarPonente(Ponente p){
        int m=0;
        String consulta = "INSERT INTO Ponente (Cod_Ponente,Nombres,Apellido_Pat," +
                "Apellido_Mat,CorreoElectronico,Provincia,Ciudad,Pais,Direccion," +
                "Telefono,Password,FechaNacimiento,Sexo,Institucion,DNI,Cargo) "+
                "VALUES('"+p.getCodigo_Ponente()+"','"+p.getNombres()+"','" +
                p.getApellido_Pat()+"','"+p.getApellido_Mat()+"','"+
                p.getCorreoElectronico()+"','"+p.getProvincia()+"','"+
                p.getCiudad()+"','"+p.getPais()+"','"+p.getDireccion()+"','"+
                p.getTelefono()+"','"+p.getPassword()+"','"+p.getFechaNacimiento()+"','"+
                p.getSexo()+"','"+p.getInstitucion()+"','"+p.getDNI()+"','"+
                p.getCargo()+"')";
        try{
            m = operacion(consulta);
        }
        catch(Exception e){
            System.out.println("Error insertando nuevo cliente");
            e.printStackTrace();
        }
        return m;
    }

    public int guardarFicheroPonente(Ponente p, String file) {
        String consulta = "UPDATE Ponente " +
                "SET filename ='"+file+"' "+
                "WHERE dni ='"+p.getDNI()+"'";
        int m=0;
        try{
            m = operacion(consulta);
        }
        catch(Exception e){
            e.printStackTrace();
            System.out.println("Error al guardar fichero en la bd");
        }
        return m;
    }
    
}
