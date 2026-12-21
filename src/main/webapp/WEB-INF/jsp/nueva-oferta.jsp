<%-- P8: publicar una oferta. Recibe los catálogos ("tipos", "zonas", "listaTitulaciones",
     "listaTecnologias") y, si hay un error, "error" y "campoError" (nombre del campo).
     Los campos conservan lo escrito (param) y las casillas marcadas. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Publicar oferta"/>
<c:set var="seccion" value="nuevaOferta"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<div class="panel formulario-ancho">
<h1>Publicar oferta</h1>

<c:choose>
<c:when test="${not sessionScope.usuario.validado}">
  <p class="aviso aviso-info" role="status">Tu empresa está <strong>pendiente de validación</strong>.
    Podrás publicar ofertas cuando el administrador la valide.</p>
</c:when>
<c:otherwise>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert">
    <c:if test="${not empty campoError}"><strong>&#9888; Revisa los campos marcados.</strong></c:if>
    <c:out value="${error}"/>
  </p>
</c:if>

<p class="ayuda">Los campos marcados con * son obligatorios.</p>

<form method="post" action="${pageContext.request.contextPath}/empresa/nueva-oferta" novalidate class="confirmar"
      data-pregunta="¿Publicar la oferta?" data-boton="Publicar"
      data-texto="La verán todos los estudiantes en el listado de ofertas. Podrás cerrarla cuando quieras desde «Mis ofertas».">
  <input type="hidden" name="csrf" value="${sessionScope.csrf}">

  <div class="rejilla">
    <div>
      <label for="titulo">Título *</label>
      <input id="titulo" name="titulo" maxlength="150" value="<c:out value='${param.titulo}'/>"
        <c:if test="${campoError == 'titulo'}">aria-invalid="true" aria-describedby="error-campo"</c:if>>
      <c:if test="${campoError == 'titulo'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>
    <div>
      <label for="tipo">Tipo *</label>
      <select id="tipo" name="tipo" <c:if test="${campoError == 'tipo'}">aria-invalid="true" aria-describedby="error-campo"</c:if>>
        <option value="">Elige el tipo</option>
        <c:forEach var="t" items="${tipos}">
          <option value="${t.id}" <c:if test="${param.tipo == t.id}">selected</c:if>><c:out value="${t.nombre}"/></option>
        </c:forEach>
      </select>
      <c:if test="${campoError == 'tipo'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>

    <div>
      <label for="remuneracion">Remuneración (€/mes) *</label>
      <%-- Al abrir el formulario vale 0: en las pruebas con usuarios costaba entender qué poner si no se paga --%>
      <c:set var="remuneracion" value="${pageContext.request.method == 'GET' ? '0' : param.remuneracion}"/>
      <input id="remuneracion" name="remuneracion" inputmode="decimal" value="<c:out value='${remuneracion}'/>"
        aria-describedby="ayuda-remuneracion<c:if test="${campoError == 'remuneracion'}"> error-campo</c:if>"
        <c:if test="${campoError == 'remuneracion'}">aria-invalid="true"</c:if>>
      <p class="ayuda" id="ayuda-remuneracion">Déjalo en 0 si la oferta no está remunerada.</p>
      <c:if test="${campoError == 'remuneracion'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>
    <div>
      <label for="horas">Horas semanales *</label>
      <input id="horas" name="horas" type="number" min="1" max="40" value="<c:out value='${param.horas}'/>"
        <c:if test="${campoError == 'horas'}">aria-invalid="true" aria-describedby="error-campo"</c:if>>
      <c:if test="${campoError == 'horas'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>

    <div>
      <label for="duracion">Duración (meses) *</label>
      <input id="duracion" name="duracion" type="number" min="1" max="36" value="<c:out value='${param.duracion}'/>"
        <c:if test="${campoError == 'duracion'}">aria-invalid="true" aria-describedby="error-campo"</c:if>>
      <c:if test="${campoError == 'duracion'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>
    <div>
      <label for="fechaLimite">Fecha límite de inscripción *</label>
      <input id="fechaLimite" name="fechaLimite" type="date" value="<c:out value='${param.fechaLimite}'/>"
        <c:if test="${campoError == 'fechaLimite'}">aria-invalid="true" aria-describedby="error-campo"</c:if>>
      <c:if test="${campoError == 'fechaLimite'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>

    <div>
      <label for="modalidad">Modalidad *</label>
      <select id="modalidad" name="modalidad" <c:if test="${campoError == 'modalidad'}">aria-invalid="true" aria-describedby="error-campo"</c:if>>
        <option value="presencial">Presencial</option>
        <option value="hibrida" <c:if test="${param.modalidad == 'hibrida'}">selected</c:if>>Híbrida</option>
        <option value="remoto" <c:if test="${param.modalidad == 'remoto'}">selected</c:if>>En remoto</option>
      </select>
      <c:if test="${campoError == 'modalidad'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>
    <div>
      <label for="zona">Zona (obligatoria si no es en remoto)</label>
      <select id="zona" name="zona" <c:if test="${campoError == 'zona'}">aria-invalid="true" aria-describedby="error-campo"</c:if>>
        <option value="">Sin zona</option>
        <c:forEach var="z" items="${zonas}">
          <option value="${z.id}" <c:if test="${param.zona == z.id}">selected</c:if>><c:out value="${z.nombre}"/></option>
        </c:forEach>
      </select>
      <c:if test="${campoError == 'zona'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    </div>
  </div>

  <label for="descripcion">Descripción *</label>
  <textarea id="descripcion" name="descripcion" rows="4"
    <c:if test="${campoError == 'descripcion'}">aria-invalid="true" aria-describedby="error-campo"</c:if>><c:out value="${param.descripcion}"/></textarea>
  <c:if test="${campoError == 'descripcion'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>

  <label for="requisitos">Requisitos (opcional)</label>
  <textarea id="requisitos" name="requisitos" rows="3"><c:out value="${param.requisitos}"/></textarea>

  <fieldset class="grupo <c:if test="${campoError == 'titulaciones'}">grupo-error</c:if>"
    <c:if test="${campoError == 'titulaciones'}">aria-describedby="error-campo"</c:if>>
    <legend>Titulaciones a las que se dirige *</legend>
    <c:if test="${campoError == 'titulaciones'}"><p class="error-campo" id="error-campo"><c:out value="${error}"/></p></c:if>
    <div class="casillas">
      <c:forEach var="t" items="${listaTitulaciones}">
        <label class="casilla"><input type="checkbox" name="titulaciones" value="${t.id}"
          <c:if test="${titulacionesMarcadas.contains(t.id)}">checked</c:if>> <c:out value="${t.nombre}"/></label>
      </c:forEach>
    </div>
  </fieldset>

  <fieldset class="grupo">
    <legend>Tecnologías (opcional)</legend>
    <div class="casillas">
      <c:forEach var="t" items="${listaTecnologias}">
        <label class="casilla"><input type="checkbox" name="tecnologias" value="${t.id}"
          <c:if test="${tecnologiasMarcadas.contains(t.id)}">checked</c:if>> <c:out value="${t.nombre}"/></label>
      </c:forEach>
    </div>
  </fieldset>

  <button type="submit" class="boton boton-ancho">Publicar</button>
</form>

</c:otherwise>
</c:choose>
</div>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
