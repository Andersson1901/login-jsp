<%-- Autor: Rodriguez Alvarado Andersson Eduardo --%>
<%@tag body-content="empty" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@attribute name="registro" required="true" type="modelo.Auditable"%>
<c:if test="${not empty registro.fechaCreacion}">
<div class="col-12"><div class="alert alert-light border mb-0 small">
<strong>Auditoría:</strong>
Creado el <fmt:formatDate value="${registro.fechaCreacion}" pattern="dd/MM/yyyy HH:mm"/> por <c:out value="${registro.usuarioCreacion}"/>.
<c:choose><c:when test="${not empty registro.fechaModificacion}">Última modificación el <fmt:formatDate value="${registro.fechaModificacion}" pattern="dd/MM/yyyy HH:mm"/> por <c:out value="${registro.usuarioModificacion}"/>.</c:when><c:otherwise>Sin modificaciones posteriores.</c:otherwise></c:choose>
</div></div>
</c:if>
