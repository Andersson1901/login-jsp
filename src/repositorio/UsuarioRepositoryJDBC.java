// Autor: Rodriguez Alvarado Andersson Eduardo
package repositorio;

import conexion.ConexionBD;
import modelo.Consulta;
import modelo.Pagina;
import modelo.Usuario;
import modelo.ResultadoAcceso;
import util.Seguridad;
import java.sql.*;
import java.util.*;

public class UsuarioRepositoryJDBC implements UsuarioRepository {
    private static final Map<String,String> COLUMNAS=Paginador.columnas("usuario","usuario","nombre","CONCAT(nombres,' ',apellidos)","dni","dni","correo","correo","rol","rol","estado","estado","creacion","fecha_creacion","modificacion","fecha_modificacion");
    @Override public Pagina<Usuario> buscar(Consulta consulta) throws SQLException {
        return new Paginador("SELECT * FROM usuarios",COLUMNAS,"id_usuario","id_usuario").general("usuario","nombres","apellidos","dni").buscar(consulta,this::mapear);
    }
    @Override public List<Usuario> listar() throws SQLException { return listar(""); }

    @Override public Usuario buscarPorUsuario(String usuario) throws SQLException {
        try (Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("SELECT * FROM usuarios WHERE usuario=?")) {
            p.setString(1,usuario); try(ResultSet r=p.executeQuery()) { return r.next()?mapear(r):null; }
        }
    }
    private Usuario mapear(ResultSet r) throws SQLException {
        Usuario u = new Usuario();
        u.setIdUsuario(r.getInt("id_usuario")); u.setNombres(r.getString("nombres"));
        u.setApellidos(r.getString("apellidos")); u.setDni(r.getString("dni")); u.setCorreo(r.getString("correo"));
        u.setNombreNegocio(r.getString("nombre_negocio"));
        u.setUsuario(r.getString("usuario")); u.setRol(r.getString("rol")); u.setEstado(r.getString("estado"));
        u.setIntentosFallidos(r.getInt("intentos_fallidos"));
        u.setUltimoAcceso(r.getTimestamp("ultimo_acceso"));
        AuditoriaJDBC.mapear(r, u);
        return u;
    }

    public List<Usuario> listar(String busqueda) throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (Connection c = ConexionBD.getInstancia().getConexion();
             PreparedStatement p = c.prepareStatement("SELECT * FROM usuarios WHERE usuario LIKE ? OR nombres LIKE ? OR apellidos LIKE ? OR dni LIKE ? ORDER BY id_usuario")) {
            for (int i=1; i<=4; i++) p.setString(i, "%" + busqueda + "%");
            try (ResultSet r=p.executeQuery()) { while (r.next()) lista.add(mapear(r)); }
        }
        return lista;
    }
    public Usuario buscarPorId(Integer id) throws SQLException {
        try (Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("SELECT * FROM usuarios WHERE id_usuario=?")) {
            p.setInt(1,id); try (ResultSet r=p.executeQuery()) { return r.next() ? mapear(r) : null; }
        }
    }
    private void parametros(PreparedStatement p, Usuario u) throws SQLException {
        p.setString(1,u.getNombres()); p.setString(2,u.getApellidos()); p.setString(3,u.getDni());
        p.setString(4,u.getCorreo()); p.setString(5,u.getUsuario()); p.setString(6,u.getRol()); p.setString(7,u.getEstado()); p.setString(8,u.getNombreNegocio());
    }
    public void guardar(Usuario u) throws SQLException {
        try (Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("INSERT INTO usuarios(nombres,apellidos,dni,correo,usuario,rol,estado,nombre_negocio,clave_hash,usuario_creacion) VALUES(?,?,?,?,?,?,?,?,?,?)", Statement.RETURN_GENERATED_KEYS)) {
            parametros(p,u); p.setString(9,u.getClaveHash()); p.setString(10,AuditoriaJDBC.usuario(u.getUsuarioCreacion())); p.executeUpdate();
            try (ResultSet r=p.getGeneratedKeys()) { if(r.next()) u.setIdUsuario(r.getInt(1)); }
        }
    }
    public void actualizar(Usuario u) throws SQLException {
        try (Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("UPDATE usuarios SET nombres=?,apellidos=?,dni=?,correo=?,usuario=?,rol=?,estado=?,nombre_negocio=?,intentos_fallidos=CASE WHEN ?='ACTIVO' THEN 0 ELSE intentos_fallidos END,fecha_modificacion=CURRENT_TIMESTAMP,usuario_modificacion=? WHERE id_usuario=?")) {
            parametros(p,u); p.setString(9,u.getEstado()); p.setString(10,AuditoriaJDBC.usuario(u.getUsuarioModificacion())); p.setInt(11,u.getIdUsuario());
            if(p.executeUpdate()==0) throw new IllegalArgumentException("El usuario ya no existe.");
        }
    }
    public void eliminar(Integer id) throws SQLException {
        try (Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("DELETE FROM usuarios WHERE id_usuario=?")) {
            p.setInt(1,id); p.executeUpdate();
        }
    }
    public void desbloquear(Integer id) throws SQLException { desbloquear(id, "SISTEMA"); }
    @Override public void desbloquear(Integer id, String usuarioModificacion) throws SQLException {
        try (Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("UPDATE usuarios SET estado='ACTIVO',intentos_fallidos=0,fecha_modificacion=CURRENT_TIMESTAMP,usuario_modificacion=? WHERE id_usuario=?")) {
            p.setString(1,AuditoriaJDBC.usuario(usuarioModificacion)); p.setInt(2,id); p.executeUpdate();
        }
    }
    public void cambiarClave(Integer id, String hash) throws SQLException { cambiarClave(id, hash, "SISTEMA"); }
    @Override public void cambiarClave(Integer id, String hash, String usuarioModificacion) throws SQLException {
        try (Connection c=ConexionBD.getInstancia().getConexion(); PreparedStatement p=c.prepareStatement("UPDATE usuarios SET clave_hash=?,token_recuperacion=NULL,token_expira=NULL,fecha_modificacion=CURRENT_TIMESTAMP,usuario_modificacion=? WHERE id_usuario=?")) {
            p.setString(1,hash); p.setString(2,AuditoriaJDBC.usuario(usuarioModificacion)); p.setInt(3,id); p.executeUpdate();
        }
    }
    @Override public void simularRecuperacion(String correo) throws SQLException {
        // El token nunca se devuelve al navegador ni se escribe en los registros.
        byte[] aleatorio=new byte[32];
        new java.security.SecureRandom().nextBytes(aleatorio);
        String hash;
        try {
            hash=java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(aleatorio));
        } catch(java.security.NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
        try(Connection c=ConexionBD.getInstancia().getConexion();
            PreparedStatement p=c.prepareStatement("UPDATE usuarios SET token_recuperacion=?,token_expira=DATE_ADD(NOW(),INTERVAL 15 MINUTE) WHERE correo=? AND estado='ACTIVO'")) {
            p.setString(1,hash); p.setString(2,correo); p.executeUpdate();
        }
    }
    private static final String HASH_SIMULADO = Seguridad.generarHash("ComparacionDeTiempo");

    public ResultadoAcceso autenticar(String nombre, String clave) throws SQLException {
        try (Connection conexion = ConexionBD.getInstancia().getConexion()) {
            conexion.setAutoCommit(false);
            try {
                Usuario usuario = null;
                try (PreparedStatement consulta = conexion.prepareStatement("SELECT * FROM usuarios WHERE usuario=? FOR UPDATE")) {
                    consulta.setString(1, nombre);
                    try (ResultSet r = consulta.executeQuery()) {
                        if (r.next()) {
                            usuario = new Usuario();
                            usuario.setIdUsuario(r.getInt("id_usuario"));
                            usuario.setUsuario(r.getString("usuario"));
                            usuario.setNombres(r.getString("nombres"));
                            usuario.setRol(r.getString("rol"));
                            usuario.setEstado(r.getString("estado"));
                            usuario.setClaveHash(r.getString("clave_hash"));
                            usuario.setIntentosFallidos(r.getInt("intentos_fallidos"));
                        }
                    }
                }
                boolean coincide = Seguridad.verificar(clave, usuario == null ? HASH_SIMULADO : usuario.getClaveHash());
                if (usuario == null) {
                    conexion.commit();
                    return new ResultadoAcceso(null, false);
                }
                if (!"ACTIVO".equals(usuario.getEstado())) {
                    conexion.commit();
                    return new ResultadoAcceso(null, true);
                }
                if (coincide) {
                    try (PreparedStatement cambio = conexion.prepareStatement("UPDATE usuarios SET intentos_fallidos=0, ultimo_acceso=CURRENT_TIMESTAMP WHERE id_usuario=?")) {
                        cambio.setInt(1, usuario.getIdUsuario());
                        cambio.executeUpdate();
                    }
                    conexion.commit();
                    usuario.setClaveHash(null);
                    return new ResultadoAcceso(usuario, false);
                }
                int intentos = usuario.getIntentosFallidos() + 1;
                try (PreparedStatement cambio = conexion.prepareStatement("UPDATE usuarios SET intentos_fallidos=?, estado=? WHERE id_usuario=?")) {
                    cambio.setInt(1, intentos);
                    cambio.setString(2, intentos >= 3 ? "BLOQUEADO" : "ACTIVO");
                    cambio.setInt(3, usuario.getIdUsuario());
                    cambio.executeUpdate();
                }
                conexion.commit();
                return new ResultadoAcceso(null, intentos >= 3);
            } catch (SQLException | RuntimeException e) {
                conexion.rollback();
                throw e;
            }
        }
    }
}
