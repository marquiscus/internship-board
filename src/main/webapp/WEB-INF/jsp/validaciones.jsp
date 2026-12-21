<%-- P10: cuentas pendientes de validar. Recibe del Servlet "pendientes" (lista de UsuarioVO). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Validaciones"/>
<c:set var="seccion" value="validaciones"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<h1>Validaciones pendientes</h1>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert"><c:out value="${error}"/></p>
</c:if>

<c:choose>
  <c:when test="${empty pendientes and empty error}">
    <div class="panel"><p>No hay solicitudes pendientes.</p></div>
  </c:when>
  <c:when test="${not empty pendientes}">
    <div class="panel tabla-contenedor">
      <table class="tabla">
        <thead>
          <tr><th scope="col">Nombre</th><th scope="col">Tipo</th><th scope="col">Correo</th>
              <th scope="col">Registro</th><th scope="col"><span class="solo-lector">Acciones</span></th></tr>
        </thead>
        <tbody>
          <c:forEach var="u" items="${pendientes}">
            <tr>
              <td><c:out value="${u.nombre}"/></td>
              <td>${u.rol == 'empresa' ? 'Empresa' : 'Estudiante'}</td>
              <td><c:out value="${u.correo}"/></td>
              <td>${Formato.fecha(u.fechaRegistro.toLocalDate())}</td>
              <td class="acciones">
                <form method="post" action="${pageContext.request.contextPath}/admin/validaciones" class="en-linea confirmar"
                      data-pregunta="¿Validar esta cuenta?" data-boton="Validar"
                      data-texto="<c:out value='${u.nombre}'/> podrá ${u.rol == 'empresa' ? 'publicar ofertas' : 'inscribirse en ofertas'}. Esta decisión no se puede deshacer desde la web.">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="accion" value="validar">
                  <input type="hidden" name="idUsuario" value="${u.idUsuario}">
                  <input type="hidden" name="nombre" value="<c:out value='${u.nombre}'/>">
                  <button type="submit" class="boton boton-pequeno">Validar<span class="solo-lector"> a <c:out value="${u.nombre}"/></span></button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/admin/validaciones" class="en-linea confirmar" data-peligro
                      data-pregunta="¿Rechazar esta solicitud?" data-boton="Rechazar"
                      data-texto="<c:out value='${u.nombre}'/> no podrá iniciar sesión en la bolsa.">
                  <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                  <input type="hidden" name="accion" value="rechazar">
                  <input type="hidden" name="idUsuario" value="${u.idUsuario}">
                  <input type="hidden" name="nombre" value="<c:out value='${u.nombre}'/>">
                  <button type="submit" class="boton boton-peligro-borde">Rechazar<span class="solo-lector"> a <c:out value="${u.nombre}"/></span></button>
                </form>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:when>
</c:choose>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
