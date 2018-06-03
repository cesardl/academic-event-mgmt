package Controladora;

import org.junit.Test;

import java.sql.ResultSet;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/**
 * Created on 02/06/2018.
 *
 * @author Cesardl
 */
public class ControladorTest {

    private Controlador controlador = new Controlador();

    @Test
    public void verificarAsistente() {
        boolean result = controlador.verificarAsistente("1", "123456789");
        assertTrue(result);
    }

    @Test
    public void enviarAsistente() {
    }

    @Test
    public void registrarUsuario() {
    }

    @Test
    public void tipoAsistente() {
        ResultSet result = controlador.tipoAsistente();

        assertNotNull(result);
    }

    @Test
    public void ultCodigo() {
    }

    @Test
    public void enviarConferencias() {
    }
}