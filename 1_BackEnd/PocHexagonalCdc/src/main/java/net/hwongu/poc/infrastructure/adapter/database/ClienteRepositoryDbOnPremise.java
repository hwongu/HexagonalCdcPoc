package net.hwongu.poc.infrastructure.adapter.database;

import net.hwongu.poc.domain.model.Cliente;
import net.hwongu.poc.domain.port.out.ClienteRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * <strong>Rol</strong> Adaptador de infraestructura para repositorio On Premise usando JDBC
 *
 * <p>
 * Actuo como implementacion concreta del puerto de salida {@link ClienteRepository} para la base Db_OnPremise
 * basada en PostgreSQL. Traduzco las operaciones del dominio a SQL orientado al esquema legacy en ingles
 * y mapeo los resultados a {@link Cliente}.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Aislar el detalle de persistencia legacy en la capa Infrastructure, permitiendo que el dominio trabaje con un modelo
 * unificado mientras la migracion convive con dos esquemas distintos.
 * </p>
 *
 * <p>
 * <strong>Nota</strong> En esta PoC Db_OnPremise actua como base destino. No es la fuente de verdad del cambio.
 * Los registros en la tabla customers se actualizan como resultado de eventos CDC capturados en Db_Cloud por Debezium
 * y publicados en Kafka, que luego un consumidor aplica en este esquema legacy. Este adaptador no conoce Kafka ni
 * Debezium, solo expone operaciones JDBC para leer el estado y, cuando aplique, permitir escrituras desde el proceso
 * de replicacion.
 * </p>
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public class ClienteRepositoryDbOnPremise implements ClienteRepository {

    private final String URL = "jdbc:postgresql://localhost:5441/Db_OnPremise";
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
            INSERT INTO customers (business_name, total_balance) 
            VALUES (?, ?)
            """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getNombre());
            stmt.setDouble(2, cliente.getSaldo());
            stmt.executeUpdate();
            System.out.println("[ONPREMISE] INSERT exitoso en 'customers': %s".formatted(cliente.getNombre()));
        } catch (SQLException e) {
            System.err.println("Error al insertar en Legacy: %s".formatted(e.getMessage()));
        }
    }

    private void actualizar(Cliente cliente) {
        String sql = """
            UPDATE customers 
            SET business_name = ?, total_balance = ? 
            WHERE id = ?
            """;
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, cliente.getNombre());
            stmt.setDouble(2, cliente.getSaldo());
            stmt.setInt(3, cliente.getId());
            if (stmt.executeUpdate() > 0) {
                System.out.println("[ONPREMISE] UPDATE exitoso para ID: %d".formatted(cliente.getId()));
            }
        } catch (SQLException e) {
            System.err.println("Error al actualizar en Legacy: %s".formatted(e.getMessage()));
        }
    }

    @Override
    public Cliente buscarPorId(Integer id) {
        String sql = "SELECT id, business_name, total_balance FROM customers WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en búsqueda Legacy: %s".formatted(e.getMessage()));
        }
        return null;
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, business_name, total_balance FROM customers ORDER BY id ASC";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar Legacy: %s".formatted(e.getMessage()));
        }
        return lista;
    }

    @Override
    public void eliminar(Integer id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            if (stmt.executeUpdate() > 0) {
                System.out.println("[ONPREMISE] DELETE exitoso para ID: %d".formatted(id));
            }
        } catch (SQLException e) {
            System.err.println("Error al eliminar en Legacy: %s".formatted(e.getMessage()));
        }
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id"),
                rs.getString("business_name"),
                rs.getDouble("total_balance")
        );
    }
}