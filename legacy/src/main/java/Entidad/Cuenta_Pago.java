/*
 * Cuenta_Pago.java
 *
 * Created on 4 de julio de 2006, 08:41 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 * @author kristina
 */
public class Cuenta_Pago {

    /**
     * Creates a new instance of Cuenta_Pago
     */
    private String Cod_Cuenta;
    private int Codigo_Tipo;
    private String Concepto;
    private float Monto;
    private char Estado;

    public Cuenta_Pago() {
        setCod_Cuenta("");
        setCodigo_Tipo(0);
        setConcepto("");
        setMonto(0);
        setEstado('N');
    }

    public Cuenta_Pago(String Cod_Cuenta, int Codigo_Tipo, String Concepto, float Monto, char Estado) {
        setCod_Cuenta(Cod_Cuenta);
        setCodigo_Tipo(Codigo_Tipo);
        setConcepto(Concepto);
        setMonto(Monto);
        setEstado(Estado);
    }

    public String getCod_Cuenta() {
        return Cod_Cuenta;
    }

    public void setCod_Cuenta(String Cod_Cuenta) {
        this.Cod_Cuenta = Cod_Cuenta;
    }

    public int getCodigo_Tipo() {
        return Codigo_Tipo;
    }

    public void setCodigo_Tipo(int Codigo_Tipo) {
        this.Codigo_Tipo = Codigo_Tipo;
    }

    public String getConcepto() {
        return Concepto;
    }

    public void setConcepto(String Concepto) {
        this.Concepto = Concepto;
    }

    public float getMonto() {
        return Monto;
    }

    public void setMonto(float Monto) {
        this.Monto = Monto;
    }

    public char getEstado() {
        return Estado;
    }

    public void setEstado(char Estado) {
        this.Estado = Estado;
    }
}
