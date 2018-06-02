<%@page contentType="text/html"%>
<%@page pageEncoding="UTF-8"%>
<%@page import="Entidad.*"%>
<%@page import="Controladora.*"%>
<%@page import="java.lang.*"%>
<%--
The taglib directive below imports the JSTL library. If you uncomment it,
you must also add the JSTL library to the project. The Add Library... action
on Libraries node in Projects view can be used to add the JSTL 1.1 library.
--%>
<%--
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%> 
--%>

<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
   "http://www.w3.org/TR/html4/loose.dtd">

<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Registro</title>
    </head>
    <body>
    <%
    String codigo;   
    Controlador cont=new Controlador();
    codigo=cont.ultCodigo();
    int codi=Integer.parseInt(codigo);
    codi=codi+1;
    codigo=Integer.toString(codi);
    Asistente asis=new Asistente();
    asis.setCod_asistente(codigo);
    asis.setNombres(request.getParameter("nombres"));
    asis.setApellido_Pat(request.getParameter("apellidopaterno"));
    asis.setApellido_Mat(request.getParameter("apellidomaterno"));
    asis.setPassword(request.getParameter("password"));
    asis.setDNI(request.getParameter("dni"));
    asis.setDireccion(request.getParameter("direccion"));
    asis.setCorreoElectronico(request.getParameter("correoid")+request.getParameter("correoemp"));
    asis.setFechaNacimiento(request.getParameter("fechanacimiento"));
    asis.setCargo(request.getParameter("cargo"));
    asis.setInstitucion(request.getParameter("institucion"));    
    asis.setSexo(request.getParameter("sexo").charAt(0));
    asis.setCod_tipo(Integer.parseInt(request.getParameter("procedencia")));    
    asis.setTelefono(request.getParameter("telefono"));
    asis.setCiudad(request.getParameter("ciudad"));
    asis.setProvincia(request.getParameter("provincia"));
    asis.setPais(request.getParameter("pais"));
    int er=cont.registrarUsuario(asis);
    if(er==0)
    {    
    %>
    <h1>
    Usuario Registrado correctamente
    <br>
    Su Codigo de Usuario es: <%= asis.getCod_asistente()%>
    </h1>
    <%
    }
    else
    {
    %>    
    <h1>
    Error en 
    <%
     if(er==1)
     {
    %>
     Password
    <%     
     }
     else
     {
      if(er==2)
      {
    %>
      Correo
    <% }
      else
      {if(er==3){
    %>
       Correo y Password      
     <% }}
     }
    %>
    </h1>
    <%
    }   
    %>
    
    <%--
    This example uses JSTL, uncomment the taglib directive above.
    To test, display the page like this: index.jsp?sayHello=true&name=Murphy
    --%>
    <%--
    <c:if test="${param.sayHello}">
        <!-- Let's welcome the user ${param.name} -->
        Hello ${param.name}!
    </c:if>
    --%>
    
    </body>
</html>
