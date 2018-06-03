package Controladora;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;

/**
 * Created on 03/06/2018.
 *
 * @author Cesardl
 */
public class LogoutServlet extends HttpServlet {

    private static final long serialVersionUID = -2256195585277263104L;

    private static final Logger LOG = LoggerFactory.getLogger(LogoutServlet.class);

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        LOG.info("Cerrando sesion");

        response.setContentType("text/html");
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (cookie.getName().equals("JSESSIONID")) {
                    LOG.debug("JSESSIONID=" + cookie.getValue());
                }
                cookie.setMaxAge(0);
                response.addCookie(cookie);
            }
        }
        //invalidate the session if exists
        HttpSession session = request.getSession(false);
        LOG.info("User=" + session.getAttribute("ponente"));
        if (session != null) {
            session.invalidate();
        }
        //no encoding because we have invalidated the session
        response.sendRedirect("ponentesIngreso.html");
    }
}
