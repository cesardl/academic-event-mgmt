/*
 * Ponencia.java
 *
 * Created on 4 de julio de 2006, 09:57 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 *
 * @author kristina
 */
public class Ponencia {
    
    /** Creates a new instance of Ponencia */
    private String Cod_Ponencia;
    private String Codigo_Ponente;
    private String Titulo;
    private String Descripcion;
    private String LinkDescarga;
    public Ponencia() {
        setCod_Ponencia("");
        setCodigo_Ponente("");
        setTitulo("");
        setDescripcion("");
        setLinkDescarga("");
    }
    
    public Ponencia(String CodPonencia,String CodigoPonente,String titulo,String descripcion,String linkdescarga) {
        setCod_Ponencia(CodPonencia);
        setCodigo_Ponente(CodigoPonente);
        setTitulo(titulo);
        setDescripcion(descripcion);
        setLinkDescarga(linkdescarga);
    }
    
    public String getCod_Ponencia() {
        return Cod_Ponencia;
    }

    public void setCod_Ponencia(String Cod_Ponencia) {
        this.Cod_Ponencia = Cod_Ponencia;
    }

    public String getCodigo_Ponente() {
        return Codigo_Ponente;
    }

    public void setCodigo_Ponente(String Codigo_Ponente) {
        this.Codigo_Ponente = Codigo_Ponente;
    }

    public String getTitulo() {
        return Titulo;
    }

    public void setTitulo(String Titulo) {
        this.Titulo = Titulo;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String Descripcion) {
        this.Descripcion = Descripcion;
    }

    public String getLinkDescarga() {
        return LinkDescarga;
    }

    public void setLinkDescarga(String LinkDescarga) {
        this.LinkDescarga = LinkDescarga;
    }
    
}
