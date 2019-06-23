<%@page contentType="text/html" %>
<%@page pageEncoding="UTF-8" %>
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
    <title>Ingreso de usuario</title>
    <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
    <style type="text/css">
        <!--
        .Estilo1 {
            font-size: 18px;
            color: #000099;
        }

        .Estilo2 {
            font-family: "Comic Sans MS", serif
        }

        .Estilo3 {
            font-family: "Comic Sans MS", serif;
            font-size: 18px;
            color: #000066;
        }

        .Estilo5 {
            font-family: "Comic Sans MS", serif;
            color: #000066;
        }

        -->
    </style>
    <script type="application/javascript">
        // This is called with the results from from FB.getLoginStatus().
        function statusChangeCallback(response) {
            console.log('statusChangeCallback');
            console.log(response);
            // The response object is returned with a status field that lets the
            // app know the current login status of the person.
            // Full docs on the response object can be found in the documentation
            // for FB.getLoginStatus().
            if (response.status === 'connected') {
                // Logged into your app and Facebook.
                testAPI();
            } else {
                // The person is not logged into your app or we are unable to tell.
                document.getElementById('status').innerHTML = 'Please log ' +
                    'into this app.';
            }
        }

        // This function is called when someone finishes with the Login
        // Button.  See the onlogin handler attached to it in the sample
        // code below.
        function checkLoginState() {
            FB.getLoginStatus(function (response) {
                statusChangeCallback(response);
            });
        }

        window.fbAsyncInit = function () {
            FB.init({
                appId: '1426125810974832',
                cookie: true,  // enable cookies to allow the server to access
                               // the session
                xfbml: true,  // parse social plugins on this page
                version: 'v3.1' // use graph api version 2.8
            });

            // Now that we've initialized the JavaScript SDK, we call
            // FB.getLoginStatus().  This function gets the state of the
            // person visiting this page and can return one of three states to
            // the callback you provide.  They can be:
            //
            // 1. Logged into your app ('connected')
            // 2. Logged into Facebook, but not your app ('not_authorized')
            // 3. Not logged into Facebook and can't tell if they are logged into
            //    your app or not.
            //
            // These three cases are handled in the callback function.

            FB.getLoginStatus(function (response) {
                statusChangeCallback(response);
            });

        };

        // Load the SDK asynchronously
        (function(d, s, id) {
            var js, fjs = d.getElementsByTagName(s)[0];
            if (d.getElementById(id)) return;
            js = d.createElement(s); js.id = id;
            js.src = 'https://connect.facebook.net/es_ES/sdk.js#xfbml=1&version=v3.1&appId=1426125810974832&autoLogAppEvents=1';
            fjs.parentNode.insertBefore(js, fjs);
        }(document, 'script', 'facebook-jssdk'));

        // Here we run a very simple test of the Graph API after login is
        // successful.  See statusChangeCallback() for when this call is made.
        function testAPI() {
            console.log('Welcome!  Fetching your information.... ');
            FB.api('/me', function (response) {
                console.log('Successful login for: ' + response.name);
                document.getElementById('status').innerHTML =
                    'Thanks for logging in, ' + response.name + '!';
            });
        }
    </script>
</head>

<body>
<p>&nbsp;</p>
<p>&nbsp;</p>
<form method="post" action="Bienvenido.jsp">
    <table width="357" border="1" align="center">
        <tr>
            <td width="335" height="101">&nbsp;<span class="Estilo1">
                <span class="Estilo5">C&oacute;digo </span></span><span class="Estilo2">&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</span>
                <input name="codigo" type="text" id="codigo">
                <p class="Estilo3">&nbsp;Contrase&ntilde;a&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;
                    <input name="password" type="password" id="password">
                </p>
                <form name="form1" method="post" action="">
                    <div align="center">
                        <input type="submit" name="Submit" value="Ingresar">
                    </div>
                </form>
            </td>
        </tr>
    </table>
    <br>
    <table width="357" border="1" align="center">
        <tr>
            <td>
                <div id="fb-root"></div>
                <div class="fb-login-button" data-max-rows="1" data-size="large" data-button-type="continue_with" data-show-faces="false" data-auto-logout-link="true" data-use-continue-as="false"></div>
            </td>
        </tr>
        <tr>
            <td>
                <div id="status"></div>
            </td>
        </tr>
    </table>
    <table width="357" height="54" border="1" align="center">
        <tr>
            <td>
                <form method="post" action="registrarUsuario.jsp">
            <td width="323" height="48" align="center" valign="middle"><p align="center"><span class="Estilo1"><span
                    class="Estilo5">A&uacute;n no est&aacute; registrado?&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;</span></span>
                <input type="submit" name="Submit2" value="Registrarse">
            </p>
                <form name="form2" method="post" action="">
                    <div align="right"></div>
                </form>
            </td>
        </tr>
    </table>
</form>
<p>&nbsp;</p>
</body>
</html>
