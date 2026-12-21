<%-- P9: estadísticas. Recibe del Servlet "e" (EstadisticasVO).
     Las gráficas son barras hechas con HTML y CSS (sin librerías): cada barra lleva su número
     escrito, así que también se leen con lector de pantalla. --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="vista.Formato" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Estadísticas"/>
<c:set var="seccion" value="estadisticas"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>

<h1>Estadísticas</h1>

<c:if test="${not empty error}">
  <p class="aviso aviso-error" role="alert"><c:out value="${error}"/></p>
</c:if>

<c:if test="${not empty e}">
  <%-- Cifras principales --%>
  <ul class="cifras">
    <li class="cifra"><span class="valor">${e.ofertasVigentes}</span> ofertas activas</li>
    <li class="cifra"><span class="valor">${Formato.numero(e.porcentajeInscritos)} %</span> estudiantes inscritos en alguna oferta</li>
    <li class="cifra"><span class="valor">${Formato.numero(e.remuneracionMedia)} €</span> remuneración media al mes</li>
    <li class="cifra">
      <a href="${pageContext.request.contextPath}/admin/validaciones">
        <span class="valor">${e.cuentasPendientes}</span> cuentas pendientes de validar</a>
    </li>
    <li class="cifra"><span class="valor">${Formato.numero(e.mediaInscripciones)}</span> inscripciones por estudiante</li>
    <li class="cifra"><span class="valor">${e.activosUltimoMes}</span> estudiantes activos en los últimos 30 días</li>
  </ul>
  <p class="ayuda">Ofertas activas: con el plazo abierto. Los porcentajes y medias de estudiantes cuentan solo cuentas
    validadas e inscripciones activas. Remuneración media: de las ofertas activas remuneradas.</p>

  <%-- Actividad: ofertas por mes, estado de las ofertas y usuarios --%>
  <div class="tres-columnas">
    <section class="panel">
      <h2>Ofertas publicadas por mes</h2>
      <ul class="grafica-columnas" aria-label="Ofertas publicadas en los últimos 6 meses">
        <c:forEach var="m" items="${e.ofertasPorMes}">
          <li>
            <span class="numero">${m.valor1}</span>
            <span class="columna" style="height: ${m.valor1 * 130 / e.maxOfertasMes}px"></span>
            <span class="mes">${Formato.mes(m.nombre)}</span>
          </li>
        </c:forEach>
      </ul>
    </section>

    <section class="panel">
      <h2>Estado de las ofertas</h2>
      <table class="tabla tabla-compacta">
        <thead><tr><th scope="col">Estado</th><th scope="col">Ofertas</th></tr></thead>
        <tbody>
          <c:forEach var="f" items="${e.ofertasPorEstado}">
            <tr>
              <td>
                <c:choose>
                  <c:when test="${f.nombre == 'vigente'}">Activas</c:when>
                  <c:when test="${f.nombre == 'vencida'}">Plazo vencido</c:when>
                  <c:otherwise>Cerradas</c:otherwise>
                </c:choose>
              </td>
              <td>${f.valor1}</td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </section>

    <section class="panel">
      <h2>Usuarios por perfil</h2>
      <table class="tabla tabla-compacta">
        <thead><tr><th scope="col">Perfil</th><th scope="col">Usuarios</th><th scope="col">Pendientes</th></tr></thead>
        <tbody>
          <c:forEach var="f" items="${e.usuariosPorPerfil}">
            <tr>
              <td>
                <c:choose>
                  <c:when test="${f.nombre == 'estudiante'}">Estudiantes</c:when>
                  <c:when test="${f.nombre == 'empresa'}">Empresas</c:when>
                  <c:otherwise>Administradores</c:otherwise>
                </c:choose>
              </td>
              <td>${f.valor1}</td>
              <td>${f.valor2}</td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </section>
  </div>

  <%-- Participación por titulación --%>
  <section class="panel bloque">
    <h2>Participación por titulación</h2>
    <p class="ayuda">Qué parte de los estudiantes de cada titulación se ha inscrito en alguna oferta, y cuántas ofertas
      activas hay para cada uno.</p>
    <div class="tabla-contenedor-simple">
      <table class="tabla">
        <thead>
          <tr><th scope="col">Titulación</th><th scope="col">Estudiantes</th><th scope="col">Inscritos</th>
              <th scope="col">Participación</th><th scope="col">Ofertas activas</th><th scope="col">Ofertas por estudiante</th></tr>
        </thead>
        <tbody>
          <c:forEach var="f" items="${e.titulaciones}">
            <tr>
              <td><c:out value="${f.nombre}"/></td>
              <td>${f.valores[0]}</td>
              <td>${f.valores[1]}</td>
              <td class="celda-barra">
                <span class="barra-progreso"><span style="width: ${f.valores[3]}%"></span></span>
                ${Formato.numero(f.valores[3])} %
              </td>
              <td>${f.valores[2]}</td>
              <td>${Formato.numero(f.valores[4])}</td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </div>
  </section>

  <div class="dos-columnas">
    <section class="panel">
      <h2>Empresas de mayor interés</h2>
      <table class="tabla">
        <thead><tr><th scope="col">Empresa</th><th scope="col">Inscritos</th><th scope="col">Media por oferta</th></tr></thead>
        <tbody>
          <c:forEach var="f" items="${e.empresas}">
            <tr><td><c:out value="${f.nombre}"/></td><td>${Formato.numero(f.valor1)}</td><td>${Formato.numero(f.valor2)}</td></tr>
          </c:forEach>
        </tbody>
      </table>
    </section>

    <section class="panel">
      <h2>Tecnologías: oferta, demanda y desajuste</h2>
      <p class="ayuda">Compara lo que piden las ofertas activas con lo que dicen dominar los estudiantes. Arriba, las
        tecnologías en las que faltan perfiles: pistas sobre qué formación reforzar.</p>
      <table class="tabla">
        <thead><tr><th scope="col">Tecnología</th><th scope="col">Ofertas</th><th scope="col">Estudiantes</th>
                   <th scope="col">Situación</th></tr></thead>
        <tbody>
          <c:forEach var="f" items="${e.tecnologias}">
            <tr>
              <td><c:out value="${f.nombre}"/></td>
              <td>${Formato.numero(f.valor1)}</td>
              <td>${Formato.numero(f.valor2)}</td>
              <td>
                <span class="estado ${f.etiqueta == 'Nadie la domina' or f.etiqueta == 'Faltan perfiles' ? 'estado-alerta' : (f.etiqueta == 'Cubierta' ? 'estado-activa' : 'estado-cerrada')}">
                  <c:out value="${f.etiqueta}"/></span>
              </td>
            </tr>
          </c:forEach>
        </tbody>
      </table>
    </section>
  </div>
</c:if>

<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
