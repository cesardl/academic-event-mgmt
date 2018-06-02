<%@page contentType="text/html"%>
<%@page pageEncoding="UTF-8"%>
<%@page import="Controladora.*"%>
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
<title>Documento sin t&iacute;tulo</title>
<meta http-equiv="Content-Type" content="text/html; charset=iso-8859-1">
<style type="text/css">
<!--
.Estilo1 {
	font-size: 18px;
	color: #000099;
}
.Estilo2 {font-family: "Comic Sans MS"}
.Estilo3 {
	font-family: "Comic Sans MS";
	font-size: 18px;
	color: #000066;
}
.Estilo5 {font-family: "Comic Sans MS"; color: #000066; }
-->
</style>
</head>

<body>
<p>&nbsp;</p>
<p>&nbsp;</p>
<form method="post" action="Bienvenido.jsp">
<table width="345" height="189" border="1" align="center">
  <tr>
    <td width="335" height="101">&nbsp;<span class="Estilo1"><span class="Estilo5">C&oacute;digo </span></span><span class="Estilo2"> &nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</span>          
      <input name="codigo" type="text" id="codigo">      
      <p class="Estilo3">&nbsp;Contrase&ntilde;a&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
        <input name="password" type="password" id="password">
      </p>
      <form name="form1" method="post" action="">
        <div align="center">
          <input type="submit" name="Submit" value="Ingresar">
        </div>
      </form>      </td>
  </tr>
</table>
<br>

<table width="357" height="54" border="1" align="center">
  <tr>
  <form  method="post" action="registrarUsuario.jsp">
    <td width="323" height="48" align="center" valign="middle"><p align="center"><span class="Estilo1"><span class="Estilo5">A&uacute;n no est&aacute; registrado?&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</span></span>
        <input type="submit" name="Submit2" value="Registrarse">
        </p>
      <form name="form2" method="post" action="">
        <div align="right"></div>
      </form>      
    </td>
  </tr>
</table>
<p>&nbsp;</p>
</body>
</html>

