<!-- Autor: Rodriguez Alvarado Andersson Eduardo -->
# Análisis de la venta directa, el reporte semanal en PDF y los mejores vendedores

Las ventas se registraban solo convirtiendo una SOLPED aprobada, en tres pasos (crear, aprobar y convertir). Ahora el vendedor tiene «Nueva venta», que encadena esos tres pasos con las operaciones existentes. El reporte de ventas gana «Esta semana» y «Semana pasada», la descarga en PDF y el filtro por el mejor vendedor del mes o de hoy.

Recorrido de la venta directa: `ventas?accion=nueva` → `VentaServlet` muestra `pedido_formulario.jsp` con `nuevaVenta` → el formulario envía `accion=vender` → `vender` llama a `SolpedRepository.guardar`, `cambiarEstado("APROBADA")` y `VentaRepository.crearDesdeSolped`. Recorrido del reporte: `ReporteServlet` calcula fechas y vendedor → `ReporteRepository.ventas` y `mejorVendedor` → `reportes.jsp`, o con `formato=pdf` o `formato=xlsx` el mismo mapa de tablas va a `Pdf` o `Excel`.

Decisiones: la venta directa no crea otra transacción: cada paso conserva su propia transacción y sus reglas (cliente activo, stock, IGV). Si falla la conversión queda una SOLPED aprobada, que es un estado válido y recuperable, y el mensaje lo dice. El PDF se escribe sin librerías porque el proyecto solo trae el conector de MariaDB y JSTL. «Más ventas» es el mayor importe con IGV de ventas emitidas, igual que los ingresos del reporte, y el vendedor de una venta es quien la convirtió. Las tarjetas y el filtro son solo para ADMIN y DUENO. Queda fuera, como CV-11, que el comprador haga pedidos desde el catálogo.

Nombre de archivo: VentaServlet.java

Bloque 1:
```java
private int vender(HttpServletRequest request,int usuario) throws SQLException {
    Solped s=new Solped(); s.setIdCliente(Web.id(request,"idCliente")); s.setIdUsuario(usuario);
    s.setObservacion(Web.texto(request,"observacion",500)); s.setDetalles(detalles(request));
    solicitudes.guardar(s);
    try { solicitudes.cambiarEstado(s.getIdSolped(),"APROBADA"); return ventas.crearDesdeSolped(s.getIdSolped(),usuario); }
    catch(IllegalArgumentException e) { throw new IllegalArgumentException(e.getMessage()+" La solicitud "+s.getNroSolped()+" quedó guardada en SOLPED."); }
}
```
Explicación: Reutiliza guardar, aprobar y convertir, así que cualquier regla nueva de esas operaciones también vale aquí. El cliente y los productos se validan en `guardar`; el stock, al convertir. El usuario de la sesión queda como autor de la SOLPED y de la venta.

Nombre de archivo: ReporteRepositoryJDBC.java

Bloque 1:
```java
static final String MEJOR="SELECT u.id_usuario, u.nombres, u.apellidos, u.usuario, COUNT(*), SUM(v.total) FROM venta v JOIN usuarios u ON u.id_usuario=v.id_usuario WHERE v.estado='EMITIDA' AND DATE(v.fecha) BETWEEN ? AND ? GROUP BY u.id_usuario,u.nombres,u.apellidos,u.usuario ORDER BY SUM(v.total) DESC,COUNT(*) DESC,u.usuario LIMIT 1";
```
Explicación: Agrupa las ventas emitidas del periodo por vendedor y toma el de mayor importe; el desempate (más ventas, luego usuario) hace que el resultado sea siempre el mismo. Usa el mismo filtro de fechas que el resto del reporte, así que las tarjetas coinciden con las tablas. Sin ventas devuelve null.

Nombre de archivo: ReporteServlet.java

Bloque 1:
```java
public static LocalDate[] semana(LocalDate hoy,String semana) {
    LocalDate lunes = hoy.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    return "pasada".equals(semana) ? new LocalDate[]{lunes.minusWeeks(1),lunes.minusDays(1)} : new LocalDate[]{lunes,hoy};
}
```
Explicación: «Esta semana» va del lunes a hoy y «Semana pasada», del lunes al domingo anteriores; es público para poder probarlo sin servidor.

Bloque 2:
```java
if (mes || "hoy".equals(filtro)) {
    if (!conSemana) { desde = mes ? hoy.withDayOfMonth(1) : hoy; hasta = hoy; }
    MejorVendedor mejor = mes ? mejorMes : mejorHoy;
    if (mejor == null) throw new IllegalArgumentException(...);
    vendedor = mejor.getIdUsuario(); request.setAttribute("mejor",mejor);
}
```
Explicación: El filtro elige al vendedor y, salvo que se haya pedido una semana, el periodo con el que se midió. Sin ventas se avisa y no se cae a «toda la tienda». Solo ADMIN y DUENO llegan aquí: para el VENDEDOR `filtro` queda vacío.

Nombre de archivo: Pdf.java

Bloque 1:
```java
public static void escribir(OutputStream salida,String titulo,Map<String,List<Object[]>> secciones,int maximoFilas) throws IOException
```
Explicación: Recibe el mismo mapa de tablas que `Excel.escribir`, así que el servlet arma los datos una sola vez. Escribe un PDF 1.4 con Helvetica y WinAnsi, anchos de columna según el contenido (se recortan con «…» si no caben), números a la derecha, encabezado repetido en cada página, «Página X de Y» y un aviso cuando una tabla supera el tope. El contenido de cada página es texto ASCII con escapes octales para las tildes.

Nombre de archivo: reportes.jsp

Bloque 1:
```jsp
<button class="btn btn-outline-primary" name="semana" value="actual" formnovalidate>Esta semana</button>
<button class="btn btn-dorado" name="formato" value="pdf">Descargar PDF</button>
```
Explicación: Los botones de semana envían el mismo formulario con `semana`; `formnovalidate` evita que falten fechas escritas. Las opciones «Mejor vendedor del mes» y «de hoy» usan los valores `mes` y `hoy` del selector Vendedor, y el vendedor concreto solo se marca como elegido cuando no hay filtro.

Nombre de archivo: 08_reporte_semanal.sql

Bloque 1:
```sql
CREATE INDEX ix_venta_ranking ON venta(estado, fecha, id_usuario, total);
```
Explicación: Índice que cubre la consulta del ranking. No cambia datos. Como el filtro usa `DATE(fecha)`, el motor lo recorre completo en lugar de saltar al rango; no se midió su efecto en MariaDB.

Análisis crítico del código fuente: la venta directa no es atómica de punta a punta: si falla el último paso queda una SOLPED aprobada. Es deliberado para no duplicar las reglas de venta, pero el usuario debe verlo en SOLPED. El ranking se calcula con una consulta por periodo (dos por carga del reporte) y depende de que `venta.id_usuario` sea el vendedor; si más adelante el comprador crea pedidos (CV-11), conviene decidir si el vendedor de la venta es quien convierte o quien crea la SOLPED. El PDF corta las tablas en 500 filas y no hace gráficos; el Excel conserva el detalle completo.
