/*
 * Conferencia.java
 *
 * Created on 4 de julio de 2006, 09:42 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 * @author kristina
 */
public class Conferencia {

    /**
     * Creates a new instance of Conferencia
     */
    private String Codigo_Conferencia;
    private String Nombre;
    private String Descripcion;
    private String Cod_Auspiciador;

    public Conferencia() {
        setCodigo_Conferencia("");
        setNombre("");
        setDescripcion("");
        setCod_Auspiciador("");
    }

    public Conferencia(String CodigoConferencia, String nombre, String descripcion, String codauspiciador) {
        setCodigo_Conferencia(CodigoConferencia);
        setNombre(nombre);
        setDescripcion(descripcion);
        setCod_Auspiciador(codauspiciador);
    }

    public String getCodigo_Conferencia() {
        return Codigo_Conferencia;
    }

    public void setCodigo_Conferencia(String Codigo_Conferencia) {
        this.Codigo_Conferencia = Codigo_Conferencia;
    }

    public String getNombre() {
        return Nombre;
    }

    public void setNombre(String Nombre) {
        this.Nombre = Nombre;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String Descripcion) {
        this.Descripcion = Descripcion;
    }

    public String getCod_Auspiciador() {
        return Cod_Auspiciador;
    }

    public void setCod_Auspiciador(String Cod_Auspiciador) {
        this.Cod_Auspiciador = Cod_Auspiciador;
    }

}
