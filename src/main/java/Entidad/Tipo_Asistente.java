/*
 * Tipo_Asistente.java
 *
 * Created on 4 de julio de 2006, 08:36 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 *
 * @author kristina
 */
public class Tipo_Asistente {
    
    private int Codigo_Tipo;
    private String Descripcion;
    /** Creates a new instance of Tipo_Asistente */    
    public Tipo_Asistente() {
        setCodigo_Tipo(0);        
        setDescripcion("");
    }
    public Tipo_Asistente(int codtipo,String desc) {
        setCodigo_Tipo(codtipo);        
        setDescripcion(desc);
    }    

    public int getCodigo_Tipo() {
        return Codigo_Tipo;
    }

    public void setCodigo_Tipo(int Codigo_Tipo) {
        this.Codigo_Tipo = Codigo_Tipo;
    }

    public String getDescripcion() {
        return Descripcion;
    }

    public void setDescripcion(String Descripcion) {
        this.Descripcion = Descripcion;
    }
}
