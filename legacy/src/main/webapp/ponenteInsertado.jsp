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
   Ponente p = (Ponente) session.getAttribute("ponenteIns");
%>
<!DOCTYPE HTML PUBLIC "-//W3C//DTD HTML 4.01 Transitional//EN"
   "http://www.w3.org/TR/html4/loose.dtd">

<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Eventos - FISI</title>
    </head>
    <body>
    <%
    if(p!=null){%>
       Sr. Ponente <%= p.getNombres()%> <%= p.getApellido_Pat()%>
       <br>
       Su codigo es: <%= p.getCodigo_Ponente()%>
       <br>
       password es: <%= p.getPassword()%>
       <br>
       Guarde esos datos para su proximo ingreso...
       <%}
    %>
    </body>
</html>

