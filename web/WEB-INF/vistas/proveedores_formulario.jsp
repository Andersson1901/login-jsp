<%-- Autor: Rodriguez Alvarado Andersson Eduardo --%>
<%@page pageEncoding="UTF-8"%>
<%@include file="cabecera.jspf"%><h1 class="mb-4">Proveedor</h1><div class="card"><div class="card-body p-4"><form method="post" action="proveedores"><input type="hidden" name="csrf" value="<c:out value='${sessionScope.csrf}'/>"><input type="hidden" name="accion" value="guardar"><input type="hidden" name="id" value="${registro.idProveedor == 0 ? '' : registro.idProveedor}"><div class="row g-3">
<div class="col-md-6"><label class="form-label" for="ruc">RUC</label><input class="form-control" type="text" id="ruc" name="ruc" maxlength="11" required value="<c:out value='${registro.ruc}'/>"></div>
<div class="col-md-6"><label class="form-label" for="razonSocial">Razón social</label><input class="form-control" type="text" id="razonSocial" name="razonSocial" maxlength="150" required value="<c:out value='${registro.razonSocial}'/>"></div>
<div class="col-md-6"><label class="form-label" for="contacto">Contacto</label><input class="form-control" type="text" id="contacto" name="contacto" maxlength="100" required value="<c:out value='${registro.contacto}'/>"></div>
<div class="col-md-6"><label class="form-label" for="telefono">Teléfono</label><input class="form-control" type="text" id="telefono" name="telefono" maxlength="20" required value="<c:out value='${registro.telefono}'/>"></div>
<div class="col-md-6"><label class="form-label" for="correo">Correo</label><input class="form-control" type="email" id="correo" name="correo" maxlength="150" required value="<c:out value='${registro.correo}'/>"></div>
<div class="col-md-6"><label class="form-label" for="direccion">Dirección</label><input class="form-control" type="text" id="direccion" name="direccion" maxlength="200" required value="<c:out value='${registro.direccion}'/>"></div>
<div class="col-md-6"><label class="form-label" for="estado">Estado</label><select class="form-select" name="estado" id="estado"><option value="ACTIVO" ${registro.estado == 'ACTIVO' ? 'selected' : ''}>ACTIVO</option><option value="INACTIVO" ${registro.estado == 'INACTIVO' ? 'selected' : ''}>INACTIVO</option></select></div>
<t:auditoria_form registro="${registro}"/>
</div><div class="mt-4"><button class="btn btn-primary">Guardar</button> <a class="btn btn-outline-secondary" href="proveedores">Cancelar</a></div></form></div></div><%@include file="pie.jspf"%>
