/*
 * ControlPonentes.java
 *
 * Created on 12 de julio de 2006, 11:01 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Controladora;

import Entidad.Ponente;
import conexion.Conexion;
import java.io.*;

import javax.servlet.*;
import javax.servlet.http.*;

/**
 *
 * @author kristina
 */
public class ControlPonentes extends HttpServlet {
    
    /** Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     * @param request servlet request
     * @param response servlet response
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
    throws ServletException, IOException {
        String codigo = (String) request.getParameter("txtCodigo");
        String password = (String) request.getParameter("txtPassword");
        
        HttpSession sesion = request.getSession(true);
        Conexion con = new Conexion();
        Ponente ponente = con.buscarPonente(codigo,password);
        sesion.setAttribute("ponente",ponente);
        response.sendRedirect("MostrarPonente.jsp");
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
