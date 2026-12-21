package com.mycompany.proyecto1;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Guarda y consulta los productos en una base SQLite local.
 * El archivo queda en  ~/.proyecto1/productos.db
 */
public class ProductoDAO {

    static {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Falta la libreria sqlite-jdbc en el pom.xml", e);
        }
    }

    private final String url;

    public ProductoDAO() throws SQLException {
        File carpeta = new File(System.getProperty("user.home"), ".proyecto1");
        carpeta.mkdirs();
        url = "jdbc:sqlite:" + new File(carpeta, "productos.db").getAbsolutePath();
        crearTabla();
    }

    private Connection conectar() throws SQLException {
        return DriverManager.getConnection(url);
    }

    private void crearTabla() throws SQLException {
        try (Connection c = conectar(); Statement st = c.createStatement()) {
            st.executeUpdate("CREATE TABLE IF NOT EXISTS productos ("
                    + "codigo TEXT PRIMARY KEY, "
                    + "nombre TEXT NOT NULL, "
                    + "categoria TEXT, "
                    + "precio REAL NOT NULL DEFAULT 0, "
                    + "stock INTEGER NOT NULL DEFAULT 0, "
                    + "descripcion TEXT)");
        }
    }
    public void guardar(Producto p) throws SQLException {
        String sql = "INSERT INTO productos(codigo, nombre, categoria, precio, stock, descripcion) "
                + "VALUES(?,?,?,?,?,?) "
                + "ON CONFLICT(codigo) DO UPDATE SET "
                + "nombre=excluded.nombre, categoria=excluded.categoria, "
                + "precio=excluded.precio, stock=excluded.stock, descripcion=excluded.descripcion";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getCodigo());
            ps.setString(2, p.getNombre());
            ps.setString(3, p.getCategoria());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getStock());
            ps.setString(6, p.getDescripcion());
            ps.executeUpdate();
        }
    }

    public Producto buscarPorCodigo(String codigo) throws SQLException {
        String sql = "SELECT * FROM productos WHERE codigo = ?";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? leer(rs) : null;
            }
        }
    }

    
    public List<Producto> listar(String filtro) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos "
                + "WHERE nombre LIKE ? OR codigo LIKE ? OR categoria LIKE ? "
                + "ORDER BY nombre";
        String patron = "%" + (filtro == null ? "" : filtro.trim()) + "%";
        try (Connection c = conectar(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leer(rs));
                }
            }
        }
        return lista;
    }

    public void eliminar(String codigo) throws SQLException {
        try (Connection c = conectar();
             PreparedStatement ps = c.prepareStatement("DELETE FROM productos WHERE codigo = ?")) {
            ps.setString(1, codigo);
            ps.executeUpdate();
        }
    }

    private Producto leer(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("categoria"),
                rs.getDouble("precio"),
                rs.getInt("stock"),
                rs.getString("descripcion"));
    }
}
