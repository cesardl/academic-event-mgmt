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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.EventosFISIUtils;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * @author kristina
 */
public class ControlPonentes extends HttpServlet {

    private static final long serialVersionUID = -3830815957710183843L;

    private static final Logger LOG = LoggerFactory.getLogger(ControlPonentes.class);

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     *
     * @param request  servlet request
     * @param response servlet response
     */
    private void processRequest(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String codigo = request.getParameter("txtCodigo");
        String password = request.getParameter("txtPassword");

        Ponente ponente = new Conexion().buscarPonente(codigo, password);
        LOG.info("Se obtuvo el ponente {}", EventosFISIUtils.toString(ponente));

        if (ponente == null) {
            RequestDispatcher rd = getServletContext().getRequestDispatcher("/ponentesIngreso.html");
            PrintWriter out = response.getWriter();
            out.println("<p class='error'>No seleccion&oacute; bien.</p>");
            LOG.debug("Redirecting to ponentesIngreso.html");
            rd.include(request, response);
        } else {
            HttpSession session = request.getSession(true);
            session.setAttribute("ponente", ponente);
            //setting session to expiry in 30 mins
            session.setMaxInactiveInterval(2 * 60);

            Cookie userName = new Cookie("codigo", codigo);
            LOG.debug("Adding cookie by username");
            response.addCookie(userName);
            //Get the encoded URL string
            String encodedURL = response.encodeRedirectURL("MostrarPonente.jsp");
            LOG.debug("Redirecting to MostrarPonente.jsp");
            response.sendRedirect(encodedURL);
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
            throws ServletException, IOException {
        processRequest(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request  servlet request
     * @param response servlet response
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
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
