<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>
<%@page import="Entidad.Ponente" %>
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
    <link rel='stylesheet' href='css/styles.css'>
</head>
<body>
<%
    //allow access only if session exists
    if (ponente == null) {
        response.sendRedirect("ponentesIngreso.html");
    }
    String codigo = null;
    String sessionID = null;
    Cookie[] cookies = request.getCookies();
    if (cookies != null) {
        for (Cookie cookie : cookies) {
            if (cookie.getName().equals("codigo")) {
                codigo = cookie.getValue();
            }

            if (cookie.getName().equals("JSESSIONID")) {
                sessionID = cookie.getValue();
            }
        }
    } else {
        sessionID = session.getId();
    }
%>
<p>
    Bienvenido Sr. Ponente: <%=codigo%>: <%=ponente.getNombres()%> <%=ponente.getApellido_Pat()%><br/>
    Your Session ID = <%=sessionID %>
</p>
<h4>Ingrese el resumen de su ponencia:</h4>
<form method="POST" enctype='multipart/form-data' action="<%= response.encodeURL("UploadFichero")%>">
    Por favor, el archivo a cargar<br/><br/>
    <input type="file" name="fichero">
    <input type="submit" name="subir" value="Cargar Fichero">
</form>
<form action="<%=response.encodeURL("LogoutServlet") %>" method="post">
    <input type="submit" value="Logout" >
</form>
</body>
</html>

