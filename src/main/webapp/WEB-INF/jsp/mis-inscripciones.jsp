<%-- P6: inscripciones del estudiante. Recibe del Servlet "inscripciones". --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Mis inscripciones"/>
<c:set var="seccion" value="inscripciones"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<h1>Mis inscripciones</h1>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert"><c:out value="${error}"/></p>
</c:if>

<c:choose>
  <c:when test="${empty inscripciones and empty error}">
    <div class="panel">
      <p>Todavía no te has inscrito en ninguna oferta.</p>
      <a class="boton" href="${pageContext.request.contextPath}/ofertas">Ver ofertas</a>
    </div>
  </c:when>
  <c:when test="${not empty inscripciones}">
    <div class="panel tabla-contenedor">
      <table class="tabla">
        <thead>
          <tr><th scope="col">Oferta</th><th scope="col">Empresa</th><th scope="col">Fecha</th>
              <th scope="col">Estado</th><th scope="col"><span class="solo-lector">Acciones</span></th></tr>
        </thead>
        <tbody>
          <c:forEach var="i" items="${inscripciones}">
            <tr>
              <td><a href="${pageContext.request.contextPath}/oferta?id=${i.idOferta}"><c:out value="${i.tituloOferta}"/></a></td>
              <td><c:out value="${i.nombreEmpresa}"/></td>
              <td>${Formato.fecha(i.fechaInscripcion)}</td>
              <td>
                <c:choose>
                  <c:when test="${not i.activa}"><span class="estado estado-cerrada">Cancelada</span></c:when>
                  <c:when test="${i.ofertaAbierta}"><span class="estado estado-activa">Activa</span></c:when>
                  <c:otherwise><span class="estado estado-cerrada">Cerrada</span></c:otherwise>
                </c:choose>
              </td>
              <td>
                <c:if test="${i.activa and i.ofertaAbierta}">
                  <form method="post" action="${pageContext.request.contextPath}/estudiante/inscripciones" class="en-linea confirmar"
                        data-peligro data-pregunta="¿Cancelar la inscripción?" data-boton="Cancelar inscripción"
                        data-texto="La empresa dejará de verte como candidato en «<c:out value='${i.tituloOferta}'/>». Podrás volver a inscribirte mientras la oferta siga abierta.">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="accion" value="cancelar">
                    <input type="hidden" name="idOferta" value="${i.idOferta}">
                    <button type="submit" class="boton-enlace">Cancelar<span class="solo-lector"> la inscripción en <c:out value="${i.tituloOferta}"/></span></button>
                  </form>
                </c:if>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </c:when>
</c:choose>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
