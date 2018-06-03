/*
 * UploadFichero.java
 *
 * Created on 12 de julio de 2006, 11:02 AM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Controladora;

import Entidad.Ponente;
import conexion.Conexion;
import org.apache.commons.fileupload.DiskFileUpload;
import org.apache.commons.fileupload.FileItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Iterator;
import java.util.List;

/**
 * @author kristina
 */
public class UploadFichero extends HttpServlet {

    private static final long serialVersionUID = -3667148237820704415L;

    private static final Logger LOG = LoggerFactory.getLogger(UploadFichero.class);

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     *
     * @param request  servlet request
     * @param response servlet response
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession sesion = request.getSession(true);
        Ponente p = (Ponente) sesion.getAttribute("ponente");
        Conexion con = new Conexion();
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        //TODO output your page here
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Servlet UploadFichero</title>");
        out.println("</head>");
        out.println("<body>");
        //out.println("<h1>Servlet UploadFichero at " + request.getContextPath () + "</h1>");
        LOG.info("Comenzamos procesamiento ficheros");
        boolean b = procesaFicheros(request, out, con, p);
        if (b)
            out.println("Se carg&oacute; el fichero correcatemente");
        else
            out.println("Error en la carga del fichero intentelo nuevamente");
        out.println("</body>");
        out.println("</html>");
        out.close();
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

    private boolean procesaFicheros(HttpServletRequest req, PrintWriter out, Conexion con, Ponente p) {
        try {
            // construimos el objeto que es capaz de parsear la pericion
            DiskFileUpload fu = new DiskFileUpload();

            // maximo numero de bytes
            fu.setSizeMax(1024 * 512); // 512 K

            LOG.info("Ponemos el tamano maximo");
            // tamano por encima del cual los ficheros son escritos directamente en disco
            fu.setSizeThreshold(4096);

            // directorio en el que se escribir�n los ficheros con tamano superior al soportado en memoria
            fu.setRepositoryPath("/tmp");

            // ordenamos procesar los ficheros
            List fileItems = fu.parseRequest(req);

            if (fileItems == null) {
                LOG.debug("La lista es nula");
                return false;
            }

            out.print("<br>El n&uacute;mero de ficheros subidos es: " + fileItems.size());

            // Iteramos por cada fichero
            Iterator i = fileItems.iterator();
            FileItem actual = null;
            LOG.debug("estamos en la iteraci&oacute;n");

            while (i.hasNext()) {
                actual = (FileItem) i.next();
                String fileName = actual.getName();
                out.println("<br>Nos han subido el fichero" + fileName);

                // construimos un objeto file para recuperar el trayecto completo
                File fichero = new File(fileName);
                LOG.info("El nombre del fichero es " + fichero.getName());

                // nos quedamos solo con el nombre y descartamos el path
                fichero = new File("c:\\" + fichero.getName());

                // escribimos el fichero colgando del nuevo path
                actual.write(fichero);
                String archivo = fichero.getAbsolutePath();
                con.guardarFicheroPonente(p, archivo);
            }

        } catch (Exception e) {
            LOG.error("Error de Aplicacion", e);
            return false;
        }
        return true;
    }

}
