<%-- Inscritos en una oferta de la empresa. Recibe del Servlet "oferta" e "inscritos" (lista de InscritoVO). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Inscritos"/>
<c:set var="seccion" value="misOfertas"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<p><a class="volver" href="${pageContext.request.contextPath}/empresa/ofertas">&larr; Volver a mis ofertas</a></p>

<h1>Inscritos en «<c:out value="${oferta.titulo}"/>»</h1>
<p class="contador">${inscritos.size()} ${inscritos.size() == 1 ? 'estudiante inscrito' : 'estudiantes inscritos'},
  ordenados por compatibilidad con la oferta (titulación 40 %, tecnologías 60 %)</p>

<c:choose>
  <c:when test="${empty inscritos}">
    <div class="panel"><p>Todavía no se ha inscrito nadie en esta oferta.</p></div>
  </c:when>
  <c:otherwise>
    <c:forEach var="x" items="${inscritos}">
      <article class="tarjeta">
        <div class="titulo-tarjeta">
          <h2><c:out value="${x.nombre} ${x.apellidos}"/></h2>
          <c:set var="enc" value="${compatibilidad[x.idEstudiante]}"/>
          <c:set var="textoEncaje" value="Encaja un"/>
          <%@ include file="/WEB-INF/jsp/comun/encaje.jspf" %>
        </div>
        <p class="subtitulo">
          <c:out value="${x.titulacion}"/> ·
          <c:choose>
            <c:when test="${x.situacion == 'titulado'}">Titulado/a</c:when>
            <c:otherwise>${x.curso}º curso</c:otherwise>
          </c:choose>
          · Inscrito el ${Formato.fecha(x.fechaInscripcion)}
        </p>
        <ul class="condiciones">
          <li><a href="mailto:<c:out value='${x.correo}'/>"><c:out value="${x.correo}"/></a></li>
          <c:if test="${not empty x.telefono}"><li><c:out value="${x.telefono}"/></li></c:if>
          <c:if test="${not empty x.disponibilidad}"><li>Disponibilidad: <c:out value="${x.disponibilidad}"/></li></c:if>
        </ul>
        <c:set var="enc" value="${compatibilidad[x.idEstudiante]}"/>
        <c:if test="${not empty enc.tecnologiasQueFaltan}">
          <p class="ayuda">No domina: <c:forEach var="t" items="${enc.tecnologiasQueFaltan}" varStatus="st"><c:out value="${t}"/>${st.last ? '' : ', '}</c:forEach></p>
        </c:if>
        <c:if test="${not empty x.tecnologias}">
          <ul class="etiquetas" aria-label="Tecnologías que domina">
            <c:forEach var="t" items="${x.tecnologias}"><li><c:out value="${t}"/></li></c:forEach>
          </ul>
        </c:if>
      </article>
    </c:forEach>
  </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
