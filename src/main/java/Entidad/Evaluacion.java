/*
 * Evaluacion.java
 *
 * Created on 4 de julio de 2006, 10:00 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 *
 * @author kristina
 */
public class Evaluacion {
    
    /** Creates a new instance of Evaluacion */
    private String Cod_Ponencia;
    private String Codigo_Organizador;
    private int Calificacion;
    public Evaluacion() {
        setCod_Ponencia("");
        setCodigo_Organizador("");
        setCalificacion(0);
    }
    
    public Evaluacion(String CodPonencia,String CodigoOrganizador,int calificacion) {
        setCod_Ponencia(CodPonencia);
        setCodigo_Organizador(CodigoOrganizador);
        setCalificacion(calificacion);
    }

    public String getCod_Ponencia() {
        return Cod_Ponencia;
    }

    public void setCod_Ponencia(String Cod_Ponencia) {
        this.Cod_Ponencia = Cod_Ponencia;
    }

    public String getCodigo_Organizador() {
        return Codigo_Organizador;
    }

    public void setCodigo_Organizador(String Codigo_Organizador) {
        this.Codigo_Organizador = Codigo_Organizador;
    }

    public int getCalificacion() {
        return Calificacion;
    }

    public void setCalificacion(int Calificacion) {
        this.Calificacion = Calificacion;
    }
    
    
}
