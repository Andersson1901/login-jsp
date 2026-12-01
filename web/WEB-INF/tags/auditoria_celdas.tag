<%-- Autor: Rodriguez Alvarado Andersson Eduardo --%>
<%@tag body-content="empty" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>
<%@attribute name="registro" required="true" type="modelo.Auditable"%>
<td><c:choose><c:when test="${not empty registro.fechaCreacion}"><fmt:formatDate value="${registro.fechaCreacion}" pattern="dd/MM/yyyy HH:mm"/><br><small class="text-muted"><c:out value="${registro.usuarioCreacion}"/></small></c:when><c:otherwise>—</c:otherwise></c:choose></td>
<td><c:choose><c:when test="${not empty registro.fechaModificacion}"><fmt:formatDate value="${registro.fechaModificacion}" pattern="dd/MM/yyyy HH:mm"/><br><small class="text-muted"><c:out value="${registro.usuarioModificacion}"/></small></c:when><c:otherwise>—</c:otherwise></c:choose></td>
