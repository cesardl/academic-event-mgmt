/*
 * Auspiciador.java
 *
 * Created on 4 de julio de 2006, 09:49 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 * @author kristina
 */
public class Auspiciador {

    /**
     * Creates a new instance of Auspiciador
     */
    private String Cod_Auspiciador;
    private String Descripcion;
    private String Ruta_Imagen;
    private String Link;

    public Auspiciador() {
        setCod_Auspiciador("");
        setDescripcion("");
        setRuta_Imagen("");
        setLink("");
    }

    public Auspiciador(String codauspiciador, String descripcion, String RutaImagen, String link) {
        setCod_Auspiciador(codauspiciador);
        setDescripcion(descripcion);
        setRuta_Imagen(RutaImagen);
        setLink(link);
    }

    public String getCod_Auspiciador() {
        return Cod_Auspiciador;
    }

    public void setCod_Auspiciador(String Cod_Auspiciador) {
        this.Cod_Auspiciador = Cod_Auspiciador;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String Descripcion) {
        this.Descripcion = Descripcion;
    }

    public String getRuta_Imagen() {
        return Ruta_Imagen;
    }

    public void setRuta_Imagen(String Ruta_Imagen) {
        this.Ruta_Imagen = Ruta_Imagen;
    }

    public String getLink() {
        return Link;
    }

    public void setLink(String Link) {
        this.Link = Link;
    }

}
