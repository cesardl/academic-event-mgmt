/*
 * Asistente_Conferencia.java
 *
 * Created on 4 de julio de 2006, 10:15 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 *
 * @author kristina
 */
public class Asistente_Conferencia {
    
    /** Creates a new instance of Asistente_Conferencia */
    private String Codigo_Conferencia;
    private String Cod_Asistente;
    private char Asistio;
    private int Certificado_Entregado;
    public Asistente_Conferencia() {        
        setCodigo_Conferencia("");
        setCod_Asistente("");
        setAsistio('F');
        setCertificado_Entregado(0);
    }
    
    public Asistente_Conferencia(String CodigoConferencia,String CodAsistente,char asistio,int CertificadoEntregado) {        
        setCodigo_Conferencia(CodigoConferencia);
        setCod_Asistente(CodAsistente);
        setAsistio(asistio);
        setCertificado_Entregado(CertificadoEntregado);
    }

    public String getCodigo_Conferencia() {
        return Codigo_Conferencia;
    }

    public void setCodigo_Conferencia(String Codigo_Conferencia) {
        this.Codigo_Conferencia = Codigo_Conferencia;
    }

    public String getCod_Asistente() {
        return Cod_Asistente;
    }

    public void setCod_Asistente(String Cod_Asistente) {
        this.Cod_Asistente = Cod_Asistente;
    }

    public char getAsistio() {
        return Asistio;
    }

    public void setAsistio(char Asistio) {
        this.Asistio = Asistio;
    }

    public int getCertificado_Entregado() {
        return Certificado_Entregado;
    }

    public void setCertificado_Entregado(int Certificado_Entregado) {
        this.Certificado_Entregado = Certificado_Entregado;
    }
    
}
