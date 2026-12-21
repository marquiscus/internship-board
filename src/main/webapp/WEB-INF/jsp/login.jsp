<%-- P1 y P2: iniciar sesión. Recibe "error" y "correo" si los datos no son correctos. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Iniciar sesión"/>
<%@ include file="/WEB-INF/jsp/comun/acceso-inicio.jspf" %>

<h1>Iniciar sesión</h1>

<c:if test="${param.registro == 'ok'}">
  <p class="aviso aviso-ok" role="status">Cuenta creada. Ya puedes iniciar sesión.</p>
</c:if>
<c:if test="${param.registro == 'pendiente'}">
  <p class="aviso aviso-ok" role="status">Cuenta creada. Puedes iniciar sesión, pero algunas
    funciones no estarán disponibles hasta que el administrador valide tu cuenta.</p>
</c:if>
<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert" id="error-login">
    <strong>No se ha podido iniciar sesión.</strong> <c:out value="${error}"/>
  </p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/login" novalidate>
  <input type="hidden" name="csrf" value="${sessionScope.csrf}">

  <label for="correo">Correo electrónico</label>
  <input type="email" id="correo" name="correo" value="<c:out value='${correo}'/>" required
         autocomplete="email" <c:if test="${not empty error}">aria-invalid="true" aria-describedby="error-login"</c:if>>

  <label for="contrasena">Contraseña</label>
  <input type="password" id="contrasena" name="contrasena" required autocomplete="current-password"
         <c:if test="${not empty error}">aria-invalid="true" aria-describedby="error-login"</c:if>>

  <button type="submit" class="boton boton-ancho">Iniciar sesión</button>
</form>

<p class="alternativa">¿No tienes cuenta? <a href="${pageContext.request.contextPath}/registro">Regístrate</a></p>

<%@ include file="/WEB-INF/jsp/comun/acceso-fin.jspf" %>
