package Controladora;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletException;
import javax.servlet.http.Cookie;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.Matchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Created on 23/06/2019.
 *
 * @author Cesardl
 */
@RunWith(MockitoJUnitRunner.class)
public class ControlPonentesTest {

    @InjectMocks
    private ControlPonentes servletUnderTest;
    @Mock
    private HttpServletRequest mockRequest;
    @Mock
    private HttpSession mockHttpSession;
    @Mock
    private HttpServletResponse mockResponse;
    @Mock
    private ServletConfig mockServletConfig;
    @Mock
    private ServletContext mockServletContext;
    @Mock
    private RequestDispatcher mockRequestDispatcher;

    @Test
    public void processRequestNoExistsPonenteTest() throws ServletException, IOException {
        when(mockRequest.getParameter("txtCodigo")).thenReturn("asCaaaar");
        when(mockRequest.getParameter("txtPassword")).thenReturn("123456789");

        when(mockResponse.getWriter()).thenReturn(new PrintWriter(new StringWriter()));
        when(mockServletConfig.getServletContext()).thenReturn(mockServletContext);
        when(mockServletContext.getRequestDispatcher(anyString())).thenReturn(mockRequestDispatcher);

        servletUnderTest.doPost(mockRequest, mockResponse);

        verify(mockResponse, never()).addCookie(any());
        verify(mockResponse, never()).encodeRedirectURL(anyString());
        verify(mockResponse, never()).sendRedirect(anyString());
        verify(mockResponse, only()).getWriter();
        verify(mockResponse, times(1)).getWriter();
        verify(mockRequestDispatcher, only()).include(mockRequest, mockResponse);
        verify(mockRequestDispatcher, times(1)).include(mockRequest, mockResponse);
    }

    @Test
    public void processRequestExistsPonenteTest() throws ServletException, IOException {
        when(mockRequest.getParameter("txtCodigo")).thenReturn("Cessasee");
        when(mockRequest.getParameter("txtPassword")).thenReturn("iazDizaD");

        when(mockRequest.getSession(true)).thenReturn(mockHttpSession);

        servletUnderTest.doPost(mockRequest, mockResponse);

        verify(mockResponse, times(1)).addCookie(any(Cookie.class));
        verify(mockResponse, times(1)).encodeRedirectURL(anyString());
        verify(mockResponse, times(1)).sendRedirect(anyString());
        verify(mockRequestDispatcher, never()).include(mockRequest, mockResponse);
    }
}
