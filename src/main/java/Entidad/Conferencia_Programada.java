/*
 * Conferencia_Programada.java
 *
 * Created on 4 de julio de 2006, 10:18 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 * @author kristina
 */
public class Conferencia_Programada {

    /**
     * Creates a new instance of Conferencia_Programada
     */
    private String Codigo_Conferencia;
    private String Codigo_Ambiente;
    private String Hora_Inicio;
    private String Hora_Fin;
    private String Dia;

    public Conferencia_Programada() {
        setCodigo_Conferencia("");
        setCodigo_Ambiente("");
        setHora_Inicio("");
        setHora_Fin("");
        setDia("");
    }

    public Conferencia_Programada(String CodigoConferencia, String CodigoAmbiente, String HoraInicio, String HoraFin, String dia) {
        setCodigo_Conferencia(CodigoConferencia);
        setCodigo_Ambiente(CodigoAmbiente);
        setHora_Inicio(HoraInicio);
        setHora_Fin(HoraFin);
        setDia(dia);
    }

    public String getCodigo_Conferencia() {
        return Codigo_Conferencia;
    }

    public void setCodigo_Conferencia(String Codigo_Conferencia) {
        this.Codigo_Conferencia = Codigo_Conferencia;
    }

    public String getCodigo_Ambiente() {
        return Codigo_Ambiente;
    }

    public void setCodigo_Ambiente(String Codigo_Ambiente) {
        this.Codigo_Ambiente = Codigo_Ambiente;
    }

    public String getHora_Inicio() {
        return Hora_Inicio;
    }

    public void setHora_Inicio(String Hora_Inicio) {
        this.Hora_Inicio = Hora_Inicio;
    }

    public String getHora_Fin() {
        return Hora_Fin;
    }

    public void setHora_Fin(String Hora_Fin) {
        this.Hora_Fin = Hora_Fin;
    }

    public String getDia() {
        return Dia;
    }

    public void setDia(String Dia) {
        this.Dia = Dia;
    }

}
