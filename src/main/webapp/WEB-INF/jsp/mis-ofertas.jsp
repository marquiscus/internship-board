<%-- P7: panel de la empresa. Recibe del Servlet "ofertas" (con numInscritos). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato,modelo.OfertaService" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Mis ofertas"/>
<c:set var="seccion" value="misOfertas"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<div class="cabecera-pagina">
  <h1>Mis ofertas</h1>
  <c:if test="${sessionScope.usuario.validado}">
    <a class="boton" href="${pageContext.request.contextPath}/empresa/nueva-oferta">+ Publicar oferta</a>
  </c:if>
</div>

<c:if test="${not sessionScope.usuario.validado}">
  <p class="aviso aviso-info" role="status">Tu empresa está <strong>pendiente de validación</strong>.
    Podrás publicar ofertas cuando el administrador la valide.</p>
</c:if>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert"><c:out value="${error}"/></p>
</c:if>

<c:choose>
  <c:when test="${empty ofertas and empty error}">
    <div class="panel"><p>Todavía no has publicado ninguna oferta.</p></div>
  </c:when>
  <c:when test="${not empty ofertas}">
    <div class="panel tabla-contenedor">
      <table class="tabla">
        <thead>
          <tr><th scope="col">Oferta</th><th scope="col">Estado</th><th scope="col">Plazo</th>
              <th scope="col">Inscritos</th><th scope="col"><span class="solo-lector">Acciones</span></th></tr>
        </thead>
        <tbody>
          <c:forEach var="o" items="${ofertas}">
            <c:set var="abierta" value="${OfertaService.estaAbierta(o)}"/>
            <tr>
              <td><a href="${pageContext.request.contextPath}/oferta?id=${o.idOferta}"><c:out value="${o.titulo}"/></a></td>
              <td>
                <c:choose>
                  <c:when test="${abierta}"><span class="estado estado-activa">Activa</span></c:when>
                  <c:when test="${o.estado == 'activa'}"><span class="estado estado-cerrada">Plazo vencido</span></c:when>
                  <c:otherwise><span class="estado estado-cerrada">Cerrada</span></c:otherwise>
                </c:choose>
              </td>
              <td>${Formato.fecha(o.fechaLimite)}</td>
              <td><a class="enlace-boton-tabla" href="${pageContext.request.contextPath}/empresa/inscritos?oferta=${o.idOferta}">Ver inscritos (${o.numInscritos})<span class="solo-lector"> de <c:out value="${o.titulo}"/></span></a></td>
              <td class="acciones">
                <c:if test="${o.estado == 'activa'}">
                  <form method="post" action="${pageContext.request.contextPath}/empresa/ofertas"
                        class="en-linea confirmar" data-peligro data-pregunta="¿Cerrar esta oferta?" data-boton="Cerrar oferta"
                        data-texto="Los estudiantes ya no podrán inscribirse en «<c:out value='${o.titulo}'/>». Esta acción no se puede deshacer.">
                    <input type="hidden" name="csrf" value="${sessionScope.csrf}">
                    <input type="hidden" name="accion" value="cerrar">
                    <input type="hidden" name="idOferta" value="${o.idOferta}">
                    <button type="submit" class="boton boton-peligro-borde">Cerrar oferta<span class="solo-lector">: <c:out value="${o.titulo}"/></span></button>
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
