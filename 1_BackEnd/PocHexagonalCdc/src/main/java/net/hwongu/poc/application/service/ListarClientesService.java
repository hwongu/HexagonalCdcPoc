package net.hwongu.poc.application.service;

import net.hwongu.poc.domain.model.Cliente;
import net.hwongu.poc.domain.port.out.ClienteRepository;

import java.util.List;

/**
 * <strong>Rol</strong> Orquestador del caso de uso de listado de clientes
 *
 * <p>
 * Actuo como servicio de aplicacion que coordina la consulta de todos los {@link Cliente}
 * mediante el puerto de salida {@link ClienteRepository}. Retorno la lista a la capa de entrada
 * para que decida como presentarla en la POC.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Centralizar el caso de uso de lectura en la capa de aplicacion y mantener desacoplado
 * el acceso a datos de la implementacion concreta del repositorio.
 * </p>
 *
 * <strong>Nota</strong> Este caso de uso es de lectura y no genera cambios en la base, por lo que
 * no produce eventos CDC. La salida final depende de si el repositorio apunta a Db_OnPremise o Db_Cloud.
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public class ListarClientesService {

    private final ClienteRepository repositorio;

    public ListarClientesService(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }

    public List<Cliente> ejecutar() {
        return repositorio.listarTodos();
    }
}