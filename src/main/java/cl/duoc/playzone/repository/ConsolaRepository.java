package cl.duoc.playzone.repository;

import cl.duoc.playzone.model.*;
import cl.duoc.playzone.utils.Conexion;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConsolaRepository {
    private static final int ERROR_CLAVE_DUPLICADA = 1062;

    private static final String SQL_SELECT =
            "SELECT c.*, cl.nombre_completo, cl.telefono "
                    + "FROM consolas c LEFT JOIN clientes cl ON cl.rut = c.rut_cliente";

    private static final String SQL_INSERT =
            "INSERT INTO consolas(tipo_consola, marca, modelo, anio_lanzamiento, precio_base, fecha_ingreso, estado, "
                    + "rut_cliente, almacenamiento_gb, controles_incluidos, tamano_pantalla, tipo_pantalla, certificado_revision, codigo) "
                    + "VALUES(?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

    private static final String SQL_UPDATE =
            "UPDATE consolas SET tipo_consola=?, marca=?, modelo=?, anio_lanzamiento=?, precio_base=?, fecha_ingreso=?, estado=?, "
                    + "rut_cliente=?, almacenamiento_gb=?, controles_incluidos=?, tamano_pantalla=?, tipo_pantalla=?, certificado_revision=? "
                    + "WHERE codigo=?";

    private static final String SQL_CLIENTE =
            "INSERT INTO clientes(rut, nombre_completo, telefono) VALUES(?, ?, ?) "
                    + "ON DUPLICATE KEY UPDATE nombre_completo=VALUES(nombre_completo), telefono=VALUES(telefono)";

    public boolean agregarConsola(Consola c) throws SQLException {
        try {
            return guardar(SQL_INSERT, c);
        } catch (SQLException ex) {
            System.err.println("Error agregarConsola: " + ex.getMessage());
            if (ex.getErrorCode() == ERROR_CLAVE_DUPLICADA) {
                throw new SQLException("Ya existe una consola con el código " + c.getCodigo(),
                        ex.getSQLState(), ex.getErrorCode(), ex);
            }
            throw ex;
        }
    }

    public boolean modificarConsola(Consola c) throws SQLException {
        try {
            return guardar(SQL_UPDATE, c);
        } catch (SQLException ex) {
            System.err.println("Error modificarConsola: " + ex.getMessage());
            throw ex;
        }
    }

    private boolean guardar(String sqlConsola, Consola c) throws SQLException {
        try (Connection conn = new Conexion().getCone()) {
            conn.setAutoCommit(false);
            try {
                guardarCliente(conn, c.getCliente());
                boolean resp;
                try (PreparedStatement ps = conn.prepareStatement(sqlConsola)) {
                    cargarParametros(ps, c);
                    resp = ps.executeUpdate() == 1;
                }
                if (resp) {
                    conn.commit();
                } else {
                    conn.rollback();
                }
                return resp;
            } catch (SQLException | RuntimeException ex) {
                try {
                    conn.rollback();
                } catch (SQLException errorRollback) {
                    ex.addSuppressed(errorRollback);
                }
                throw ex;
            }
        }
    }

    private void guardarCliente(Connection conn, Cliente cli) throws SQLException {
        if (cli == null || cli.getRut() == null || cli.getRut().isBlank()) {
            return;
        }
        try (PreparedStatement ps = conn.prepareStatement(SQL_CLIENTE)) {
            ps.setString(1, cli.getRut().trim());
            ps.setString(2, cli.getNombreCompleto());
            ps.setString(3, cli.getTelefono());
            ps.executeUpdate();
        }
    }

    private void cargarParametros(PreparedStatement ps, Consola c) throws SQLException {
        Cliente cli = c.getCliente();
        LocalDate fecha = (c.getFechaIngreso() != null) ? c.getFechaIngreso() : LocalDate.now();
        EstadoConsola estado = (c.getEstado() != null) ? c.getEstado() : EstadoConsola.DISPONIBLE;

        ps.setString(2, (c.getMarca() != null) ? c.getMarca().name() : null);
        ps.setString(3, c.getModelo());
        ps.setInt(4, c.getAnioLanzamiento());
        ps.setInt(5, c.getPrecioBase());
        ps.setDate(6, Date.valueOf(fecha));
        ps.setString(7, estado.name());
        ps.setString(8, (cli != null && cli.getRut() != null) ? cli.getRut().trim() : null);

        if (c instanceof ConsolaSobremesa cs) {
            ps.setString(1, "SOBREMESA");
            ps.setInt(9, cs.getAlmacenamientoGb());
            ps.setInt(10, cs.getControlesIncluidos());
            ps.setNull(11, Types.DECIMAL);
            ps.setNull(12, Types.VARCHAR);
        } else if (c instanceof ConsolaPortatil cp) {
            ps.setString(1, "PORTATIL");
            ps.setNull(9, Types.INTEGER);
            ps.setNull(10, Types.INTEGER);
            ps.setDouble(11, cp.getTamanoPantalla());
            ps.setString(12, (cp.getTipoPantalla() != null) ? cp.getTipoPantalla().name() : null);
        } else {
            throw new SQLException("Tipo de consola no válido");
        }

        ps.setBoolean(13, c.isCertificadoRevision());
        ps.setString(14, c.getCodigo().trim());
    }

    public boolean eliminarConsola(String codigo) throws SQLException {
        try (Connection conn = new Conexion().getCone();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM consolas WHERE codigo=?")) {
            ps.setString(1, codigo.trim());
            return ps.executeUpdate() == 1;
        } catch (SQLException ex) {
            System.err.println("Error eliminarConsola: " + ex.getMessage());
            throw ex;
        }
    }

    public List<Consola> obtenerConsolas() throws SQLException {
        List<Consola> consolas = new ArrayList<>();
        Map<String, Cliente> clientes = new HashMap<>();
        try (Connection conn = new Conexion().getCone();
             PreparedStatement ps = conn.prepareStatement(SQL_SELECT);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Consola c = mapearConsola(rs, clientes);
                if (c != null) {
                    consolas.add(c);
                }
            }
        } catch (SQLException ex) {
            System.err.println("Error obtenerConsolas: " + ex.getMessage());
            throw ex;
        }
        return consolas;
    }

    public Consola obtenerConsola(String codigo) throws SQLException {
        for (Consola c : obtenerConsolas()) {
            if (c.getCodigo().equalsIgnoreCase(codigo.trim())) {
                return c;
            }
        }
        return null;
    }

    private Cliente mapearCliente(ResultSet rs, Map<String, Cliente> clientes) throws SQLException {
        String rut = rs.getString("rut_cliente");
        if (rut == null || rut.isBlank()) {
            return null;
        }
        String clave = rut.trim().toUpperCase();
        Cliente cliente = clientes.get(clave);
        if (cliente == null) {
            cliente = new Cliente(rut.trim(), rs.getString("nombre_completo"), rs.getString("telefono"));
            clientes.put(clave, cliente);
        }
        return cliente;
    }

    private Consola mapearConsola(ResultSet rs, Map<String, Cliente> clientes) throws SQLException {
        String codigo = rs.getString("codigo");
        String tipo = rs.getString("tipo_consola");
        String marcaStr = rs.getString("marca");
        Marca marca = (marcaStr != null) ? Marca.valueOf(marcaStr) : null;
        String modelo = rs.getString("modelo");
        int anioLanzamiento = rs.getInt("anio_lanzamiento");
        int precioBase = rs.getInt("precio_base");
        Date fechaSql = rs.getDate("fecha_ingreso");
        LocalDate fechaIngreso = (fechaSql != null) ? fechaSql.toLocalDate() : LocalDate.now();
        String estadoStr = rs.getString("estado");
        EstadoConsola estado = (estadoStr != null) ? EstadoConsola.valueOf(estadoStr) : EstadoConsola.DISPONIBLE;
        Cliente cliente = mapearCliente(rs, clientes);

        if ("SOBREMESA".equalsIgnoreCase(tipo)) {
            ConsolaSobremesa cs = new ConsolaSobremesa(
                    codigo, marca, modelo, anioLanzamiento,
                    precioBase, fechaIngreso, cliente,
                    rs.getInt("almacenamiento_gb"), rs.getInt("controles_incluidos")
            );
            cs.setEstado(estado);
            cs.setCertificadoRevision(rs.getBoolean("certificado_revision"));
            return cs;
        } else if ("PORTATIL".equalsIgnoreCase(tipo)) {
            String tipoPantallaStr = rs.getString("tipo_pantalla");
            TipoPantalla tipoPantalla = (tipoPantallaStr != null && !tipoPantallaStr.isBlank())
                    ? TipoPantalla.valueOf(tipoPantallaStr)
                    : null;
            ConsolaPortatil cp = new ConsolaPortatil(
                    codigo, marca, modelo, anioLanzamiento,
                    precioBase, fechaIngreso, cliente,
                    rs.getDouble("tamano_pantalla"), tipoPantalla
            );
            cp.setEstado(estado);
            cp.setCertificadoRevision(rs.getBoolean("certificado_revision"));
            return cp;
        }
        return null;
    }
}