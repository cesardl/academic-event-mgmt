package Controladora;

import Entidad.Asistente;
import Entidad.Tipo_Asistente;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Created on 02/06/2018.
 *
 * @author Cesardl
 */
public class ControladorTest {

    private Controlador controlador = new Controlador();

    @Test
    public void verificarAsistenteTest() {
        boolean result = controlador.verificarAsistente("1", "123456789");

        assertTrue(result);
    }

    @Test
    public void enviarAsistenteTest() {
        Asistente result = controlador.enviarAsistente("1", "123456789");

        assertNotNull(result.getCod_asistente());
        assertNotNull(result.getNombres());
        assertNotNull(result.getApellido_Pat());
        assertNotNull(result.getApellido_Mat());
    }

    @Test
    public void registrarUsuarioWrongFechaNacimientoFebreroTest() {
        Asistente asistente = new Asistente();
        asistente.setFechaNacimiento("1988-02-30");
        int result = controlador.registrarUsuario(asistente);

        assertEquals(100, result);
    }

    @Test
    public void tipoAsistenteTest() {
        List<Tipo_Asistente> result = controlador.tipoAsistente();

        assertNotNull(result);
        assertEquals(3, result.size());
    }

    @Test
    public void ultCodigo() {
    }

    @Test
    public void enviarConferencias() {
    }
}