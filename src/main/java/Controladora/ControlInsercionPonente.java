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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.EventosFISIUtils;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Random;

/**
 * @author kristina
 */
public class ControlInsercionPonente extends HttpServlet {

    private static final long serialVersionUID = 4593128120820845008L;

    private static final Logger LOG = LoggerFactory.getLogger(ControlInsercionPonente.class);

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     *
     * @param request  servlet request
     * @param response servlet response
     */
    private void processRequest(HttpServletRequest request, HttpServletResponse response) throws IOException {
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
        p.setFechaNacimiento(EventosFISIUtils.build(request.getParameter("optAnio"), request.getParameter("optMes"), request.getParameter("optDia")));
        p.setInstitucion(request.getParameter("optInstitucion"));
        p.setCiudad(request.getParameter("optCiudad"));
        p.setProvincia(request.getParameter("optProvincia"));
        p.setPais(request.getParameter("optPais"));
        p.setTelefono(request.getParameter("txtTelefono"));

        LOG.info("Preparando ponente {}", EventosFISIUtils.toString(p));

        if (p.getDNI().isEmpty() || p.getNombres().isEmpty()) {
            LOG.info("Wrong speaker, DNI and name are empty");
            response.sendRedirect("errorPonente.html");
            return;
        }

        //par sacar codigo y password iniciales
        char[] cod = new char[8];
        char[] pass = new char[8];
        for (int i = 0; i < cod.length; i++) {
            int h;
            String a = p.getNombres();
            do {
                h = generador.nextInt(a.length());
                LOG.trace("h {} a {}", h, a.length());
            }
            while (a.charAt(h) == ' ');
            cod[i] = a.charAt(h);
            LOG.trace("Cod {}", cod[i]);
            int k;
            String b = p.getApellido_Pat();
            do {
                k = generador.nextInt(b.length());
                LOG.trace("k {} b {}", k, b.length());
            }
            while (b.charAt(k) == ' ');
            pass[i] = b.charAt(k);
            LOG.trace("pass {}", pass[i]);
        }
        String codigo = new String(cod);
        String password = new String(pass);
        p.setCodigo_Ponente(codigo);
        p.setPassword(password);
        Conexion con = new Conexion();
        int n = con.insertarPonente(p);
        if (n == 1) {
            sesion.setAttribute("ponenteIns", p);
            response.sendRedirect("ponenteInsertado.jsp");
        } else {
            response.sendRedirect("errorPonente.html");
        }
    }

    // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">

    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request  servlet request
     * @param response servlet response
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request  servlet request
     * @param response servlet response
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        processRequest(request, response);
    }

    /**
     * Returns a short description of the servlet.
     */
    public String getServletInfo() {
        return "Short description";
    }
    // </editor-fold>
}