<%-- P4: listado de ofertas vigentes con filtros. Recibe del Servlet "ofertas", "filtro"
     (FiltroOfertasVO con lo elegido) y los catálogos "tipos", "titulaciones", "tecnologias" y "zonas". --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Ofertas"/>
<c:set var="seccion" value="ofertas"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<h1>Ofertas de prácticas y empleo</h1>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert"><c:out value="${error}"/></p>
</c:if>

<div class="listado">
  <%-- Filtros (GET: la búsqueda queda en la URL) --%>
  <%-- En el móvil los filtros se pliegan tras «Filtrar ofertas» para que las ofertas se vean sin bajar
       (problema visto en las pruebas con usuarios); en pantallas anchas se abren al cargar. --%>
  <details class="panel filtros" id="filtros" <c:if test="${filtro.activo}">open</c:if>>
    <summary><h2>Filtrar ofertas</h2></summary>
    <form method="get" action="${pageContext.request.contextPath}/ofertas" role="search">
      <label for="q">Buscar</label>
      <input id="q" name="q" type="search" placeholder="Título, empresa…" value="<c:out value='${filtro.texto}'/>">

      <label for="f-tipo">Tipo</label>
      <select id="f-tipo" name="tipo">
        <option value="">Todos</option>
        <c:forEach var="t" items="${tipos}">
          <option value="${t.id}" <c:if test="${filtro.idTipo == t.id}">selected</c:if>><c:out value="${t.nombre}"/></option>
        </c:forEach>
      </select>

      <label for="f-titulacion">Titulación</label>
      <select id="f-titulacion" name="titulacion">
        <option value="">Todas</option>
        <c:forEach var="t" items="${titulaciones}">
          <option value="${t.id}" <c:if test="${filtro.idTitulacion == t.id}">selected</c:if>><c:out value="${t.nombre}"/></option>
        </c:forEach>
      </select>

      <label for="f-tecnologia">Tecnología</label>
      <select id="f-tecnologia" name="tecnologia">
        <option value="">Todas</option>
        <c:forEach var="t" items="${tecnologias}">
          <option value="${t.id}" <c:if test="${filtro.idTecnologia == t.id}">selected</c:if>><c:out value="${t.nombre}"/></option>
        </c:forEach>
      </select>

      <label for="f-modalidad">Modalidad</label>
      <select id="f-modalidad" name="modalidad">
        <option value="">Todas</option>
        <option value="presencial" <c:if test="${filtro.modalidad == 'presencial'}">selected</c:if>>Presencial</option>
        <option value="hibrida" <c:if test="${filtro.modalidad == 'hibrida'}">selected</c:if>>Híbrida</option>
        <option value="remoto" <c:if test="${filtro.modalidad == 'remoto'}">selected</c:if>>En remoto</option>
      </select>

      <label for="f-zona">Zona</label>
      <select id="f-zona" name="zona">
        <option value="">Todas</option>
        <c:forEach var="z" items="${zonas}">
          <option value="${z.id}" <c:if test="${filtro.idZona == z.id}">selected</c:if>><c:out value="${z.nombre}"/></option>
        </c:forEach>
      </select>

      <label class="casilla"><input type="checkbox" name="remuneradas" value="1"
        <c:if test="${filtro.soloRemuneradas}">checked</c:if>> Solo remuneradas</label>

      <label for="f-orden">Ordenar por</label>
      <select id="f-orden" name="orden">
        <option value="recientes">Más recientes</option>
        <option value="remuneracion" <c:if test="${filtro.orden == 'remuneracion'}">selected</c:if>>Mayor remuneración</option>
        <option value="cercania" <c:if test="${filtro.orden == 'cercania'}">selected</c:if>>Más cerca de la EINA</option>
        <c:if test="${sessionScope.usuario.rol == 'estudiante'}">
          <option value="compatibilidad" <c:if test="${filtro.orden == 'compatibilidad'}">selected</c:if>>Más compatibles conmigo</option>
        </c:if>
      </select>

      <button type="submit" class="boton boton-ancho">Aplicar filtros</button>
      <p class="alternativa"><a href="${pageContext.request.contextPath}/ofertas">Limpiar filtros</a></p>
    </form>
  </details>
  <script>
    if (window.matchMedia('(min-width: 861px)').matches) {
      document.getElementById('filtros').open = true;
    }
  </script>

  <section aria-label="Resultados">
    <p class="contador" role="status">
      ${ofertas.size()} ${ofertas.size() == 1 ? 'oferta activa' : 'ofertas activas'}<c:if test="${filtro.activo}"> con estos filtros</c:if>
    </p>

    <c:forEach var="o" items="${ofertas}">
      <article class="tarjeta">
        <div class="titulo-tarjeta">
          <h2><a href="${pageContext.request.contextPath}/oferta?id=${o.idOferta}"><c:out value="${o.titulo}"/></a></h2>
          <c:set var="enc" value="${compatibilidad[o.idOferta]}"/>
          <c:set var="textoEncaje" value="Encajas un"/>
          <%@ include file="/WEB-INF/jsp/comun/encaje.jspf" %>
        </div>
        <p class="subtitulo"><c:out value="${o.nombreEmpresa}"/> · <c:out value="${o.nombreTipo}"/></p>
        <ul class="condiciones">
          <li><strong>${Formato.euros(o.remuneracion)}</strong></li>
          <li>${o.horasSemanales} h/semana</li>
          <li>${o.duracionMeses} meses</li>
          <li>${Formato.modalidad(o.modalidad)}<c:if test="${not empty o.nombreZona}">, <c:out value="${o.nombreZona}"/></c:if></li>
          <c:if test="${not empty o.distanciaKm}"><li>A ${Formato.numero(o.distanciaKm)} km de la EINA</li></c:if>
        </ul>
        <div class="pie-tarjeta">
          <ul class="etiquetas" aria-label="Tecnologías">
            <c:forEach var="t" items="${o.tecnologias}"><li><c:out value="${t}"/></li></c:forEach>
          </ul>
          <p class="plazo">Plazo hasta el ${Formato.fecha(o.fechaLimite)}</p>
        </div>
      </article>
    </c:forEach>

    <c:if test="${empty ofertas and empty error}">
      <div class="panel">
        <c:choose>
          <c:when test="${filtro.activo}">
            <p>No hay ofertas que cumplan estos filtros.</p>
            <a class="boton boton-secundario" href="${pageContext.request.contextPath}/ofertas">Ver todas las ofertas</a>
          </c:when>
          <c:otherwise><p>No hay ofertas activas en este momento.</p></c:otherwise>
        </c:choose>
      </div>
    </c:if>
  </section>
</div>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
