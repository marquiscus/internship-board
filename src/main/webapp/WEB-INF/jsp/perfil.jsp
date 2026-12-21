<%-- Mi perfil. Recibe del Servlet "perfil" (PerfilVO) y, según el rol, "resumen" (mapa de cifras)
     y "recomendadas" (mapa oferta → compatibilidad, solo estudiantes). --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Mi perfil"/>
<c:set var="seccion" value="perfil"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert"><c:out value="${error}"/></p>
</c:if>

<c:if test="${not empty perfil}">
<div class="perfil">
  <section class="panel tarjeta-perfil" aria-labelledby="nombre-perfil">
    <div class="perfil-cabecera">
      <span class="avatar" aria-hidden="true"><c:out value="${perfil.nombre.substring(0, 1)}"/></span>
      <div>
        <h1 id="nombre-perfil"><c:out value="${perfil.nombre}"/><c:if test="${not empty perfil.apellidos}"> <c:out value="${perfil.apellidos}"/></c:if></h1>
        <p class="subtitulo">
          <c:choose>
            <c:when test="${perfil.rol == 'estudiante'}">Estudiante</c:when>
            <c:when test="${perfil.rol == 'empresa'}">Empresa</c:when>
            <c:otherwise>Administrador</c:otherwise>
          </c:choose>
          ·
          <c:choose>
            <c:when test="${perfil.estadoValidacion == 'validado'}"><span class="estado estado-activa">Cuenta validada</span></c:when>
            <c:when test="${perfil.estadoValidacion == 'pendiente'}"><span class="estado estado-cerrada">Pendiente de validar</span></c:when>
            <c:otherwise><span class="estado estado-alerta">Rechazada</span></c:otherwise>
          </c:choose>
        </p>
      </div>
    </div>

    <dl class="datos">
      <dt>Correo</dt><dd><c:out value="${perfil.correo}"/></dd>
      <c:if test="${not empty perfil.telefono}"><dt>Teléfono</dt><dd><c:out value="${perfil.telefono}"/></dd></c:if>

      <c:if test="${perfil.rol == 'estudiante'}">
        <dt>Titulación</dt><dd><c:out value="${perfil.titulacion}"/></dd>
        <dt>Situación</dt><dd>${perfil.situacion == 'titulado' ? 'Titulado/a' : perfil.curso.toString().concat('º curso')}</dd>
        <c:if test="${not empty perfil.disponibilidad}"><dt>Disponibilidad</dt><dd><c:out value="${perfil.disponibilidad}"/></dd></c:if>
      </c:if>

      <c:if test="${perfil.rol == 'empresa'}">
        <dt>CIF</dt><dd><c:out value="${perfil.cif}"/></dd>
        <c:if test="${not empty perfil.sector}"><dt>Sector</dt><dd><c:out value="${perfil.sector}"/></dd></c:if>
        <c:if test="${not empty perfil.web}"><dt>Web</dt><dd><c:out value="${perfil.web}"/></dd></c:if>
        <c:if test="${not empty perfil.descripcion}"><dt>Descripción</dt><dd><c:out value="${perfil.descripcion}"/></dd></c:if>
      </c:if>

      <dt>Miembro desde</dt><dd>${Formato.fecha(perfil.fechaRegistro.toLocalDate())} de ${perfil.fechaRegistro.year}</dd>
    </dl>

    <c:if test="${not empty perfil.tecnologias}">
      <h2>Tecnologías que dominas</h2>
      <ul class="etiquetas">
        <c:forEach var="t" items="${perfil.tecnologias}"><li><c:out value="${t}"/></li></c:forEach>
      </ul>
    </c:if>
  </section>

  <%-- Resumen de actividad (información calculada a partir de los datos de la bolsa) --%>
  <c:if test="${not empty resumen}">
    <section class="panel" aria-labelledby="titulo-actividad">
      <h2 id="titulo-actividad">Tu actividad</h2>
      <ul class="cifras cifras-perfil">
        <c:choose>
          <c:when test="${perfil.rol == 'estudiante'}">
            <li class="cifra"><a href="${pageContext.request.contextPath}/estudiante/inscripciones">
              <span class="valor">${resumen.inscripcionesActivas}</span> inscripciones activas</a></li>
            <li class="cifra"><span class="valor">${resumen.inscripcionesTotales}</span> inscripciones en total</li>
          </c:when>
          <c:otherwise>
            <li class="cifra"><a href="${pageContext.request.contextPath}/empresa/ofertas">
              <span class="valor">${resumen.ofertasActivas}</span> ofertas activas</a></li>
            <li class="cifra"><span class="valor">${resumen.ofertasPublicadas}</span> ofertas publicadas</li>
            <li class="cifra"><span class="valor">${resumen.inscritos}</span> estudiantes inscritos</li>
          </c:otherwise>
        </c:choose>
      </ul>

      <c:if test="${perfil.rol == 'estudiante'}">
        <h2>Ofertas que más encajan contigo</h2>
        <c:choose>
          <c:when test="${empty recomendadas}"><p>Ahora mismo no hay ofertas nuevas para ti.</p></c:when>
          <c:otherwise>
            <ul class="recomendadas">
              <c:forEach var="r" items="${recomendadas}">
                <li>
                  <div>
                    <a href="${pageContext.request.contextPath}/oferta?id=${r.key.idOferta}"><c:out value="${r.key.titulo}"/></a>
                    <span class="subtitulo"><c:out value="${r.key.nombreEmpresa}"/></span>
                  </div>
                  <c:set var="enc" value="${r.value}"/><c:set var="textoEncaje" value="Encajas un"/>
                  <%@ include file="/WEB-INF/jsp/comun/encaje.jspf" %>
                </li>
              </c:forEach>
            </ul>
            <p class="ayuda">Ofertas activas en las que aún no estás inscrito, según tu titulación y tus tecnologías.</p>
          </c:otherwise>
        </c:choose>
      </c:if>
    </section>
  </c:if>
</div>
</c:if>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
