/*
 * Asistente.java
 *
 * Created on 4 de julio de 2006, 10:21 PM
 *
 * To change this template, choose Tools | Template Manager
 * and open the template in the editor.
 */

package Entidad;

/**
 * @author kristina
 */
public class Asistente {

    /**
     * Creates a new instance of Asistente
     */
    private String cod_asistente;
    private int cod_tipo;
    private String Nombres;
    private String Apellido_Pat;
    private String Apellido_Mat;
    private String CorreoElectronico;
    private String Provincia;
    private String Ciudad;
    private String Pais;
    private String Direccion;
    private String Telefono;
    private String Password;
    private String FechaNacimiento;
    private char sexo;
    private String Institucion;
    private String DNI;
    private String Cargo;

    public Asistente() {
        setCod_asistente("");
        setCod_tipo(0);
        setNombres("");
        setApellido_Pat("");
        setApellido_Mat("");
        setCorreoElectronico("");
        setProvincia("");
        setCiudad("");
        setPais("");
        setDireccion("");
        setTelefono("");
        setPassword("");
        setFechaNacimiento("");
        setSexo(' ');
        setInstitucion("");
        setDNI("");
        setCargo("");
    }

    public Asistente(String codasistente,
                     int codtipo,
                     String nombres,
                     String ApellidoPat,
                     String ApellidoMat,
                     String correoElectronico,
                     String provincia,
                     String ciudad,
                     String pais,
                     String direccion,
                     String telefono,
                     String password,
                     String fechaNacimiento,
                     char Sexo,
                     String institucion,
                     String dni,
                     String cargo) {
        setCod_asistente(codasistente);
        setCod_tipo(codtipo);
        setNombres(nombres);
        setApellido_Pat(ApellidoPat);
        setApellido_Mat(ApellidoMat);
        setCorreoElectronico(correoElectronico);
        setProvincia(provincia);
        setCiudad(ciudad);
        setPais(pais);
        setDireccion(direccion);
        setTelefono(telefono);
        setPassword(password);
        setFechaNacimiento(fechaNacimiento);
        setSexo(Sexo);
        setInstitucion(institucion);
        setDNI(dni);
        setCargo(cargo);
    }

    public String getCod_asistente() {
        return cod_asistente;
    }

    public void setCod_asistente(String cod_asistente) {
        this.cod_asistente = cod_asistente;
    }

    public int getCod_tipo() {
        return cod_tipo;
    }

    public void setCod_tipo(int cod_tipo) {
        this.cod_tipo = cod_tipo;
    }

    public String getNombres() {
        return Nombres;
    }

    public void setNombres(String Nombres) {
        this.Nombres = Nombres;
    }

    public String getApellido_Pat() {
        return Apellido_Pat;
    }

    public void setApellido_Pat(String Apellido_Pat) {
        this.Apellido_Pat = Apellido_Pat;
    }

    public String getApellido_Mat() {
        return Apellido_Mat;
    }

    public void setApellido_Mat(String Apellido_Mat) {
        this.Apellido_Mat = Apellido_Mat;
    }

    public String getCorreoElectronico() {
        return CorreoElectronico;
    }

    public void setCorreoElectronico(String CorreoElectronico) {
        this.CorreoElectronico = CorreoElectronico;
    }

    public String getProvincia() {
        return Provincia;
    }

    public void setProvincia(String Provincia) {
        this.Provincia = Provincia;
    }

    public String getCiudad() {
        return Ciudad;
    }

    public void setCiudad(String Ciudad) {
        this.Ciudad = Ciudad;
    }

    public String getPais() {
        return Pais;
    }

    public void setPais(String Pais) {
        this.Pais = Pais;
    }

    public String getDireccion() {
        return Direccion;
    }

    public void setDireccion(String Direccion) {
        this.Direccion = Direccion;
    }

    public String getTelefono() {
        return Telefono;
    }

    public void setTelefono(String Telefono) {
        this.Telefono = Telefono;
    }

    public String getPassword() {
        return Password;
    }

    public void setPassword(String Password) {
        this.Password = Password;
    }

    public String getFechaNacimiento() {
        return FechaNacimiento;
    }

    public void setFechaNacimiento(String FechaNacimiento) {
        this.FechaNacimiento = FechaNacimiento;
    }

    public char getSexo() {
        return sexo;
    }

    public void setSexo(char sexo) {
        this.sexo = sexo;
    }

    public String getInstitucion() {
        return Institucion;
    }

    public void setInstitucion(String Institucion) {
        this.Institucion = Institucion;
    }

    public String getDNI() {
        return DNI;
    }

    public void setDNI(String DNI) {
        this.DNI = DNI;
    }

    public String getCargo() {
        return Cargo;
    }

    public void setCargo(String Cargo) {
        this.Cargo = Cargo;
    }


}
