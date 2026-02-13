package net.hwongu.poc.domain.port.out;

import net.hwongu.poc.domain.model.Cliente;

import java.util.List;

/**
 * <strong>Rol</strong> Puerto de salida para persistencia y consulta de clientes
 *
 * <p>
 * Defino el contrato que la capa de aplicacion utiliza para interactuar con la persistencia de {@link Cliente}.
 * Las implementaciones viven en infraestructura y pueden apuntar a Db_OnPremise o Db_Cloud sin cambiar el dominio.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Aplicar inversion de dependencias, separando el dominio de los detalles de base de datos y drivers.
 * Este puerto habilita intercambiar adaptadores y facilita pruebas unitarias con dobles de repositorio.
 * </p>
 *
 * <strong>Nota</strong> En un escenario CDC con Debezium, las operaciones que cambian datos
 * en la base origen generan eventos que luego pueden replicarse hacia la base destino.
 * Este contrato no depende de Kafka ni Debezium, solo expresa intencion de persistencia.
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public interface ClienteRepository {

    /**
     * Persiste un nuevo cliente o actualiza uno existente.
     * En CDC, un INSERT o UPDATE disparara un evento hacia Kafka.
     */
    void guardar(Cliente cliente);

    /**
     * Recupera un cliente por su identificador unico.
     */
    Cliente buscarPorId(Integer id);

    /**
     * Recupera la lista completa de clientes.
     * Útil para validar el estado de sincronización entre Cloud y Legacy.
     */
    List<Cliente> listarTodos();

    /**
     * Elimina un cliente de la base de datos.
     * En CDC, esto genera un evento 'Delete' (o un registro 'tombstone' en Kafka)
     * que permitirá al sistema Legacy borrar el registro correspondiente.
     */
    void eliminar(Integer id);

}