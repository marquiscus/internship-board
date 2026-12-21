<%-- P5: detalle de una oferta. Recibe del Servlet "oferta", "abierta" y, si es un estudiante, "inscrito". --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="${oferta.titulo}"/>
<c:set var="seccion" value="ofertas"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<p><a class="volver" href="${pageContext.request.contextPath}/ofertas">&larr; Volver a las ofertas</a></p>

<article class="tarjeta detalle">
  <h1><c:out value="${oferta.titulo}"/></h1>
  <p class="subtitulo">
    <c:out value="${oferta.nombreEmpresa}"/> · <c:out value="${oferta.nombreTipo}"/> ·
    <c:choose>
      <c:when test="${abierta}">Plazo hasta el ${Formato.fecha(oferta.fechaLimite)}</c:when>
      <c:otherwise><strong>Plazo cerrado</strong></c:otherwise>
    </c:choose>
  </p>

  <ul class="condiciones">
    <li><strong>${Formato.euros(oferta.remuneracion)}</strong></li>
    <li>${oferta.horasSemanales} h/semana</li>
    <li>${oferta.duracionMeses} meses</li>
    <li>${Formato.modalidad(oferta.modalidad)}<c:if test="${not empty oferta.nombreZona}">, <c:out value="${oferta.nombreZona}"/></c:if></li>
    <c:if test="${not empty oferta.distanciaKm}"><li>A ${Formato.numero(oferta.distanciaKm)} km de la EINA</li></c:if>
  </ul>

  <%-- Compatibilidad con el estudiante (información calculada a partir de su perfil) --%>
  <c:if test="${not empty compatibilidad}">
    <section class="cuadro-encaje" aria-labelledby="titulo-encaje">
      <h2 id="titulo-encaje">
        <c:set var="enc" value="${compatibilidad}"/><c:set var="textoEncaje" value="Encajas un"/>
        <%@ include file="/WEB-INF/jsp/comun/encaje.jspf" %> con esta oferta
      </h2>
      <ul>
        <li>${compatibilidad.titulacionCoincide ? '✔ Está dirigida a tu titulación.' : '✘ No está dirigida a tu titulación.'}</li>
        <c:choose>
          <c:when test="${compatibilidad.tecnologiasPedidas == 0}"><li>✔ No pide tecnologías concretas.</li></c:when>
          <c:otherwise>
            <li>Dominas ${compatibilidad.tecnologiasCoincidentes} de las ${compatibilidad.tecnologiasPedidas} tecnologías que pide<c:if test="${not empty compatibilidad.tecnologiasQueFaltan}">; te falta:
              <c:forEach var="t" items="${compatibilidad.tecnologiasQueFaltan}" varStatus="st"><c:out value="${t}"/>${st.last ? '' : ', '}</c:forEach></c:if>.</li>
          </c:otherwise>
        </c:choose>
      </ul>
      <p class="ayuda">Se calcula con tu titulación (40 %) y las tecnologías de tu perfil (60 %).</p>
    </section>
  </c:if>

  <h2>Descripción</h2>
  <p class="texto-largo"><c:out value="${oferta.descripcion}"/></p>

  <c:if test="${not empty oferta.requisitos}">
    <h2>Requisitos</h2>
    <p class="texto-largo"><c:out value="${oferta.requisitos}"/></p>
  </c:if>

  <div class="pie-tarjeta">
    <ul class="etiquetas" aria-label="Tecnologías">
      <c:forEach var="t" items="${oferta.tecnologias}"><li><c:out value="${t}"/></li></c:forEach>
    </ul>

    <%-- Qué se muestra en lugar del botón depende de quién ve la página --%>
    <c:choose>
      <c:when test="${not abierta}"></c:when>
      <c:when test="${empty sessionScope.usuario}">
        <a class="boton" href="${pageContext.request.contextPath}/login">Inicia sesión para inscribirte</a>
      </c:when>
      <c:when test="${sessionScope.usuario.rol != 'estudiante'}"></c:when>
      <c:when test="${inscrito}">
        <p class="estado estado-activa">Ya estás inscrito</p>
      </c:when>
      <c:when test="${not sessionScope.usuario.validado}">
        <p class="ayuda">Podrás inscribirte cuando el administrador valide tu cuenta.</p>
      </c:when>
      <c:otherwise>
        <form method="post" action="${pageContext.request.contextPath}/estudiante/inscripciones" class="en-linea">
          <input type="hidden" name="csrf" value="${sessionScope.csrf}">
          <input type="hidden" name="accion" value="inscribir">
          <input type="hidden" name="idOferta" value="${oferta.idOferta}">
          <button type="submit" class="boton">Inscribirme</button>
        </form>
      </c:otherwise>
    </c:choose>
  </div>
</article>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
