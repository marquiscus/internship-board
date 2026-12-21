<%-- P3: crear una cuenta de estudiante o empresa. Recibe "titulaciones" y, si hay
     un error, "error"; los campos conservan lo que se había escrito (param). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Crear una cuenta"/>
<%@ include file="/WEB-INF/jsp/comun/acceso-inicio.jspf" %>

<h1>Crear una cuenta</h1>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert"><c:out value="${error}"/></p>
</c:if>

<form method="post" action="${pageContext.request.contextPath}/registro">
  <input type="hidden" name="csrf" value="${sessionScope.csrf}">

  <label for="tipo">Me registro como</label>
  <select id="tipo" name="tipo">
    <option value="estudiante">Estudiante o titulado</option>
    <option value="empresa" <c:if test="${param.tipo == 'empresa'}">selected</c:if>>Empresa</option>
  </select>

  <fieldset id="datos-estudiante" class="grupo">
    <legend>Datos del estudiante</legend>
    <label for="nombre">Nombre</label>
    <input id="nombre" name="nombre" value="<c:out value='${param.nombre}'/>" autocomplete="given-name">
    <label for="apellidos">Apellidos</label>
    <input id="apellidos" name="apellidos" value="<c:out value='${param.apellidos}'/>" autocomplete="family-name">
    <label for="titulacion">Titulación</label>
    <select id="titulacion" name="titulacion">
      <option value="">Elige tu titulación</option>
      <c:forEach var="t" items="${titulaciones}">
        <option value="${t.id}" <c:if test="${param.titulacion == t.id}">selected</c:if>><c:out value="${t.nombre}"/></option>
      </c:forEach>
    </select>
    <label for="situacion">Situación</label>
    <select id="situacion" name="situacion">
      <option value="cursando">Estoy cursando</option>
      <option value="titulado" <c:if test="${param.situacion == 'titulado'}">selected</c:if>>Ya me he titulado</option>
    </select>
    <label for="curso">Curso (si estás cursando)</label>
    <select id="curso" name="curso">
      <option value="">—</option>
      <c:forEach var="n" begin="1" end="6">
        <option value="${n}" <c:if test="${param.curso == n}">selected</c:if>>${n}º</option>
      </c:forEach>
    </select>
  </fieldset>

  <fieldset id="datos-empresa" class="grupo">
    <legend>Datos de la empresa</legend>
    <label for="nombreEmpresa">Nombre de la empresa</label>
    <input id="nombreEmpresa" name="nombreEmpresa" value="<c:out value='${param.nombreEmpresa}'/>" autocomplete="organization">
    <label for="cif">CIF</label>
    <input id="cif" name="cif" value="<c:out value='${param.cif}'/>" maxlength="9" aria-describedby="ayuda-cif">
    <p class="ayuda" id="ayuda-cif">Una letra, 7 números y un número o letra. Ejemplo: B50000001</p>
    <label for="sector">Sector (opcional)</label>
    <input id="sector" name="sector" value="<c:out value='${param.sector}'/>">
  </fieldset>

  <label for="correo">Correo electrónico</label>
  <input type="email" id="correo" name="correo" value="<c:out value='${param.correo}'/>" required
         autocomplete="email" placeholder="nia@unizar.es" aria-describedby="ayuda-correo">
  <p class="ayuda" id="ayuda-correo">Con un correo personal o de empresa, la cuenta quedará pendiente de validación.</p>

  <label for="contrasena">Contraseña (mínimo 8 caracteres)</label>
  <input type="password" id="contrasena" name="contrasena" required minlength="8"
         autocomplete="new-password" aria-describedby="ayuda-contrasena">
  <p class="ayuda" id="ayuda-contrasena">Al menos 8 caracteres.</p>

  <label for="confirmacion">Repite la contraseña</label>
  <input type="password" id="confirmacion" name="confirmacion" required minlength="8" autocomplete="new-password">

  <label class="casilla"><input type="checkbox" name="privacidad" required> Acepto la política de privacidad</label>

  <button type="submit" class="boton boton-ancho">Crear cuenta</button>
</form>

<p class="alternativa">¿Ya tienes cuenta? <a href="${pageContext.request.contextPath}/login">Inicia sesión</a></p>

<script>
  // Muestra solo los datos del tipo de cuenta elegido (sin JavaScript se ven los dos bloques)
  (function () {
    var tipo = document.getElementById('tipo');
    function actualizar() {
      var empresa = tipo.value === 'empresa';
      document.getElementById('datos-empresa').hidden = !empresa;
      document.getElementById('datos-estudiante').hidden = empresa;
    }
    tipo.addEventListener('change', actualizar);
    actualizar();
  })();
</script>

<%@ include file="/WEB-INF/jsp/comun/acceso-fin.jspf" %>
