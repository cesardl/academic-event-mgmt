package Controladora;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.runners.MockitoJUnitRunner;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Created on 02/06/2018.
 *
 * @author Cesardl
 */
@RunWith(MockitoJUnitRunner.class)
public class ControlInsercionPonenteTest {

    private static final String FAKE_URL = "fake.fk/hello";

    @InjectMocks
    private ControlInsercionPonente servletUnderTest;
    @Mock
    private HttpServletRequest mockRequest;
    @Mock
    private HttpServletResponse mockResponse;

    private StringWriter responseWriter;

    @Before
    public void setUp() throws Exception {
        //  Set up some fake HTTP requests
        when(mockRequest.getRequestURI()).thenReturn(FAKE_URL);

        // Set up a fake HTTP response.
        responseWriter = new StringWriter();
        when(mockResponse.getWriter()).thenReturn(new PrintWriter(responseWriter));
    }

    @Test
    public void processRequest() throws IOException {
        when(mockRequest.getParameter("txtDni")).thenReturn("");
        when(mockRequest.getParameter("txtNombres")).thenReturn("");
        when(mockRequest.getParameter("txtApellidoP")).thenReturn("");
        when(mockRequest.getParameter("txtApellidoM")).thenReturn("");
        when(mockRequest.getParameter("txtDireccion")).thenReturn("");
        when(mockRequest.getParameter("txtCargo")).thenReturn("");
        when(mockRequest.getParameter("optSexo")).thenReturn("M");
        when(mockRequest.getParameter("txtCorreo")).thenReturn("");
        when(mockRequest.getParameter("optAnio")).thenReturn("1970");
        when(mockRequest.getParameter("optMes")).thenReturn("01");
        when(mockRequest.getParameter("optDia")).thenReturn("01");
        when(mockRequest.getParameter("optInstitucion")).thenReturn("");
        when(mockRequest.getParameter("optCiudad")).thenReturn("");
        when(mockRequest.getParameter("optProvincia")).thenReturn("");
        when(mockRequest.getParameter("optPais")).thenReturn("");
        when(mockRequest.getParameter("txtTelefono")).thenReturn("");

        servletUnderTest.doPost(mockRequest, mockResponse);
    }
}
