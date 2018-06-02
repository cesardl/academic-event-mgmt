/*
 * ControlInsercionPonente.java
 *
 * Created on 12 de julio de 2006, 10:59 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Controladora;

import Entidad.Ponente;
import conexion.Conexion;
import java.io.*;
import java.net.*;
import java.util.Random;

import javax.servlet.*;
import javax.servlet.http.*;

/**
 *
 * @author kristina
 */
public class ControlInsercionPonente extends HttpServlet {
    
    /** Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        HttpSession sesion = request.getSession(true);
        Random generador = new Random();
        Ponente p = new Ponente();
        p.setDNI(request.getParameter("txtDni"));
        p.setNombres(request.getParameter("txtNombres"));
        p.setApellido_Pat(request.getParameter("txtApellidoP"));
        p.setApellido_Mat(request.getParameter("txtApellidoM"));
        p.setDireccion(request.getParameter("txtDireccion"));
        p.setCargo(request.getParameter("txtCargo"));
        p.setSexo(request.getParameter("optSexo").charAt(0));
        p.setCorreoElectronico(request.getParameter("txtCorreo"));
        p.setFechaNacimiento(request.getParameter("optAnio")+"-"+
                request.getParameter("optMes")+"-"+request.getParameter("optDia"));
        p.setInstitucion(request.getParameter("optInstitucion"));
        p.setCiudad(request.getParameter("optCiudad"));
        p.setProvincia(request.getParameter("optProvincia"));
        p.setPais(request.getParameter("optPais"));
        p.setTelefono(request.getParameter("txtTelefono"));
        //par sacar codigo y password iniciales
        char[] cod = new char[8];
        char[] pass = new char[8];
        for (int i = 0; i<cod.length; i++){
            int h=0;
            String a = p.getNombres();
            do{
                h = generador.nextInt(a.length());
                System.out.println("h "+h+" a "+a.length());
            }
            while(a.charAt(h)==' ');
            cod[i]=a.charAt(h);
            System.out.println("Cod "+cod[i]);
            int k=0;
            String b = p.getApellido_Pat();
            do{
                k = generador.nextInt(b.length());
                System.out.println("k "+k+" b "+b.length());
            }
            while(b.charAt(k)==' ');
            pass[i]=b.charAt(k);
            System.out.println("pass "+pass[i]);
        }
        String codigo = new String(cod);
        String password = new String(pass);
        p.setCodigo_Ponente(codigo);
        p.setPassword(password);
        Conexion con = new Conexion();
        int n = con.insertarPonente(p);
        if(n==1){
            sesion.setAttribute("ponenteIns",p);
            response.sendRedirect("ponenteInsertado.jsp");
        }
        else{
            response.sendRedirect("errorPonente.html");
        }
    }
    
    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /** Handles the HTTP <code>GET</code> method.
     * @param request servlet request
     * @param response servlet response
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        processRequest(request, response);
    }
    
    /** Handles the HTTP <code>POST</code> method.
     * @param request servlet request
     * @param response servlet response
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        processRequest(request, response);
    }
    
    /** Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Short description";
    }
    // </editor-fold>
}