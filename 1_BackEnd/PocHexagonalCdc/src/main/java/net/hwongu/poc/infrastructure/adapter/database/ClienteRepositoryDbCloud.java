package net.hwongu.poc.infrastructure.adapter.database;

import net.hwongu.poc.domain.model.Cliente;
import net.hwongu.poc.domain.port.out.ClienteRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * <strong>Rol</strong> Adaptador de infraestructura para repositorio Cloud usando JDBC
 *
 * <p>
 * Actuo como implementacion concreta del puerto de salida {@link ClienteRepository} para la base Db_Cloud
 * basada en PostgreSQL. Traduzco las operaciones del dominio a sentencias SQL y mapeo resultados a objetos
 * {@link Cliente}.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Encapsular el detalle de persistencia en la capa Infrastructure, evitando que Application o Domain conozcan JDBC
 * y permitiendo intercambiar esta implementacion por otra tecnologia sin afectar el core.
 * </p>
 *
 * <p>
 * <strong>Nota</strong> En esta PoC Db_Cloud actua como base origen. Las operaciones INSERT, UPDATE y DELETE
 * ejecutadas por este repositorio son capturadas por Debezium y publicadas en Kafka. Luego un consumidor aplica
 * esos cambios en Db_OnPremise, manteniendo sincronizado el esquema legacy. Este adaptador no conoce Kafka ni
 * Debezium, solo ejecuta SQL y genera los cambios que CDC replica.
 * </p>
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public class ClienteRepositoryDbCloud implements ClienteRepository {

    private final String URL = "jdbc:postgresql://localhost:5440/Db_Cloud";
    private final String USER = "postgres";
    private final String PASS = "clave";

    @Override
    public void guardar(Cliente cliente) {
        if (cliente.getId() == null) {
            insertar(cliente);
        } else {
            actualizar(cliente);
        }
    }

    private void insertar(Cliente cliente) {
        String sql = """
                INSERT INTO cliente (razon_social, saldo_actual) 
                VALUES (?, ?)
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getNombre());
            stmt.setDouble(2, cliente.getSaldo());
            stmt.executeUpdate();
            System.out.println("[CLOUD] INSERT exitoso: %s".formatted(cliente.getNombre()));
        } catch (SQLException e) {
            System.err.println("Error al insertar: %s".formatted(e.getMessage()));
        }
    }

    private void actualizar(Cliente cliente) {
        String sql = """
                UPDATE cliente 
                SET razon_social = ?, saldo_actual = ? 
                WHERE id_cliente = ?
                """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getNombre());
            stmt.setDouble(2, cliente.getSaldo());
            stmt.setInt(3, cliente.getId());
            if (stmt.executeUpdate() > 0) {
                System.out.println("[CLOUD] UPDATE ID %d completado.".formatted(cliente.getId()));
            }
        } catch (SQLException e) {
            System.err.println("Error al actualizar: %s".formatted(e.getMessage()));
        }
    }

    @Override
    public Cliente buscarPorId(Integer id) {
        String sql = "SELECT id_cliente, razon_social, saldo_actual FROM cliente WHERE id_cliente = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error de búsqueda: %s".formatted(e.getMessage()));
        }
        return null;
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, razon_social, saldo_actual FROM cliente ORDER BY id_cliente ASC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar: %s".formatted(e.getMessage()));
        }
        return lista;
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM cliente WHERE id_cliente = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            if (stmt.executeUpdate() > 0) {
                System.out.println("[CLOUD] DELETE ID %d exitoso.".formatted(id));
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar: %s".formatted(e.getMessage()));
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id_cliente"),
                rs.getString("razon_social"),
                rs.getDouble("saldo_actual")
        );
    }
}
