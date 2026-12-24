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
import org.apache.commons.fileupload.FileItem;
import org.apache.commons.fileupload.FileUploadException;
import org.apache.commons.fileupload.disk.DiskFileItemFactory;
import org.apache.commons.fileupload.servlet.ServletFileUpload;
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
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author kristina
 */
public class UploadFichero extends HttpServlet {

    private static final long serialVersionUID = -3667148237820704415L;

    private static final Logger LOG = LoggerFactory.getLogger(UploadFichero.class);

    private File saveDir;

    @Override
    public void init() {
        saveDir = new File(getServletConfig().getInitParameter("saveDir"));
    }

    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code> methods.
     *
     * @param request  servlet request
     * @param response servlet response
     */
    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        HttpSession sesion = request.getSession(true);
        Ponente p = (Ponente) sesion.getAttribute("ponente");
        Conexion con = new Conexion();
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Servlet UploadFichero</title>");
        out.println("<link rel='stylesheet' href='css/styles.css'>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h3>Servlet UploadFichero at " + request.getContextPath() + "</h3>");
        LOG.info("Comenzamos procesamiento ficheros");
        boolean b = procesaFicheros(request, out, con, p);
        if (b) {
            out.println("Se carg&oacute; el fichero correcatemente");
        } else {
            out.println("Error en la carga del fichero intentelo nuevamente");
        }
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
        boolean isMultipart = ServletFileUpload.isMultipartContent(req);
        if (!isMultipart) {
            LOG.warn("La peticion no es multipart, no tiene ficheros para procesar");
            return false;
        }

        if (!saveDir.isDirectory()) {
            boolean created = saveDir.mkdir();
            if (created) {
                LOG.info("Se creo el directorio temporal {}", saveDir);
            } else {
                LOG.warn("No se pudo crear el directorio temporal {}", saveDir);
            }
        }

        try {
            DiskFileItemFactory factory = new DiskFileItemFactory();
            // directorio en el que se escribir�n los ficheros con tamano superior al soportado en memoria
            factory.setRepository(saveDir);
            // tamano por encima del cual los ficheros son escritos directamente en disco
            factory.setSizeThreshold(4096);

            // construimos el objeto que es capaz de parsear la pericion
            ServletFileUpload fu = new ServletFileUpload(factory);

            // maximo numero de bytes
            fu.setSizeMax(1024 * 512); // 512 K

            LOG.debug("Ponemos el tamano maximo");

            // ordenamos procesar los ficheros
            List<FileItem> fileItems = fu.parseRequest(req).stream()
                    .filter(fileItem -> !fileItem.isFormField() && fileItem.getSize() > 0)
                    .collect(Collectors.toList());

            if (fileItems.isEmpty()) {
                LOG.warn("La lista esta vacia");
                out.print("<br>No se cargo ningun archivo<br />");
                return false;
            }

            out.print("<br>El n&uacute;mero de ficheros subidos es: " + fileItems.size() + "<br />");

            // Iteramos por cada fichero
            LOG.debug("estamos en la iteraci&oacute;n");

            for (FileItem actual : fileItems) {
                String fileName = actual.getName();
                out.println("<br />Se ha subido el fichero <b><i>" + fileName + "</i></b><br /><br />");

                // construimos un objeto file para recuperar el trayecto completo
                LOG.info("El nombre del fichero es {}, content-type {}", fileName, actual.getContentType());

                // nos quedamos solo con el nombre y descartamos el path
                File fichero = new File(saveDir, fileName);

                // escribimos el fichero colgando del nuevo path
                actual.write(fichero);

                String archivo = fichero.getAbsolutePath();
                int result = con.guardarFicheroPonente(p, archivo);
                LOG.info("Fichero guardado {}, se actualizo {} registro", archivo, result);
            }

        } catch (Exception e) {
            LOG.error("Error de Aplicacion", e);
            out.print("<p class='error'>No selecciono bien<br /><br />");
            out.print("Message:<br/>" + e.getMessage());
            out.print("</p>");
            return false;
        }
        return true;
    }

}
