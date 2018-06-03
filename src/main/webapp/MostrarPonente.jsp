<%@page contentType="text/html"%>
<%@page pageEncoding="UTF-8"%>
<%@page import="Entidad.Ponente"%>
<%--
The taglib directive below imports the JSTL library. If you uncomment it,
you must also add the JSTL library to the project. The Add Library... action
on Libraries node in Projects view can be used to add the JSTL 1.1 library.
--%>
<%--
<%@taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%> 
--%>
<%
   Ponente ponente = (Ponente) session.getAttribute("ponente");
%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
   "http://www.w3.org/TR/html4/loose.dtd">

<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Sistema de Eventos</title>
    </head>
    <body>
    <% 
    if(ponente != null){%>
    Bienvenido Sr. Ponente: <b><%=ponente.getNombres()%> <%=ponente.getApellido_Pat()%></b>
	<br>
	<br>
	Ingrese el resumen de su ponencia:
	<br>
	<form method="POST" enctype='multipart/form-data' action="UploadFichero">
Por favor, el archivo a cargar
<br><input type="file" name="fichero">
<input type="submit" name="subir" value="Cargar Fichero">
</form>
    <%}else{%>
        No selecciono bien
    <%} %>
    </body>
</html>

