/*
 * Tipo_Equipo_Organizador.java
 *
 * Created on 4 de julio de 2006, 09:55 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 * @author kristina
 */
public class Tipo_Equipo_Organizador {

    /**
     * Creates a new instance of Tipo_Equipo_Organizador
     */
    private String Codigo_Tipo_Equipo;
    private String Descripcion;
    private String Rol;

    public Tipo_Equipo_Organizador() {
        setCodigo_Tipo_Equipo("");
        setDescripcion("");
        setRol("");
    }

    public Tipo_Equipo_Organizador(String CodigoTipoEquipo, String descripcion, String rol) {
        setCodigo_Tipo_Equipo(CodigoTipoEquipo);
        setDescripcion(descripcion);
        setRol(rol);
    }

    public String getCodigo_Tipo_Equipo() {
        return Codigo_Tipo_Equipo;
    }

    public void setCodigo_Tipo_Equipo(String Codigo_Tipo_Equipo) {
        this.Codigo_Tipo_Equipo = Codigo_Tipo_Equipo;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String Descripcion) {
        this.Descripcion = Descripcion;
    }

    public String getRol() {
        return Rol;
    }

    public void setRol(String Rol) {
        this.Rol = Rol;
    }

}
