<%-- Página de error genérica (404 y 500), configurada en web.xml --%>
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="titulo" value="Error"/>
<%@ include file="/WEB-INF/jsp/comun/cabecera.jspf" %>
<h1>Algo ha ido mal</h1>
<p>La página que buscas no existe o se ha producido un error.</p>
<p><a href="${pageContext.request.contextPath}/ofertas">Volver a las ofertas</a></p>
<%@ include file="/WEB-INF/jsp/comun/pie.jspf" %>
