/*
 * Ambiente.java
 *
 * Created on 4 de julio de 2006, 09:53 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 *
 * @author kristina
 */
public class Ambiente {
    
    /** Creates a new instance of Ambiente */
    private String Codigo_Ambiente;
    private int Capacidad;
    private String Ubicacion;
    public Ambiente() {
        setCodigo_Ambiente("");
        setCapacidad(0);
        setUbicacion("");
    }
    
    public Ambiente(String CodigoAmbiente,int capacidad,String ubicacion) {        
        setCodigo_Ambiente(CodigoAmbiente);
        setCapacidad(capacidad);
        setUbicacion(ubicacion);
    }

    public String getCodigo_Ambiente() {
        return Codigo_Ambiente;
    }

    public void setCodigo_Ambiente(String Codigo_Ambiente) {
        this.Codigo_Ambiente = Codigo_Ambiente;
    }

    public int getCapacidad() {
        return Capacidad;
    }

    public void setCapacidad(int Capacidad) {
        this.Capacidad = Capacidad;
    }

    public String getUbicacion() {
        return Ubicacion;
    }

    public void setUbicacion(String Ubicacion) {
        this.Ubicacion = Ubicacion;
    }
    
}
