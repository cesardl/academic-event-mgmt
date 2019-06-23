package Controladora;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * Created on 15/09/2018.
 *
 * @author Cesardl
 */
public class FacebookCallbackServlet extends HttpServlet {

    private static final long serialVersionUID = 7855498522066854395L;

    private static final Logger LOG = LoggerFactory.getLogger(FacebookCallbackServlet.class);

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        LOG.info("Receiving callback from Facebook");
    }
}
