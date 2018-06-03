<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>
<%@page import="Controladora.Controlador" %>
<%@page import="Entidad.Asistente" %>
<%@page import="java.sql.ResultSet" %>
<%@page import="java.sql.SQLException" %>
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
    <link rel='stylesheet' href='css/styles.css'>
    <title>Usuario</title>
</head>
<body>
<%
    Controlador cont = new Controlador();
    if (cont.verificarAsistente(request.getParameter("codigo"), request.getParameter("password"))) {
%>
<h1>
    BIENVENIDO(A)
    <% Asistente asis = cont.enviarAsistente(request.getParameter("codigo"), request.getParameter("password"));
    %>
    <%= "\n" + asis.getNombres() + " " + asis.getApellido_Pat()%>
</h1>
<p align="right" class="Estilo1">Eventos disponibles para la presente temporada </p>
<p align="left">
    <form method="post" action="Eventos.jsp">
        <input type="submit" name="Submit" value="Inscribirme">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
        &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;

<p>
  <textarea name="conferencias" cols="46" rows="10">
  <%
      try {
          ResultSet rs = cont.enviarConferencias();
          while (rs.next()) {%>
  Lugar:<%= rs.getString(1)%>   
  Expositor:<%= rs.getString(2) + " " + rs.getString(3) + " " + rs.getString(4)%>
  Hora de Inicio:<%= rs.getString(5)%> 
  Hora de Fin:<%= rs.getString(6)%> 
  Dia:<%= rs.getString(7)%> 
  <%
          }
      } catch (SQLException e) {
          out.print("<h2 class='error'>" + e.getMessage() + "</h2>");
      }
  %>
  </textarea>
</p>
<%
} else {
%>
<h1 class="error">ERROR DE ACCESO</h1>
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

