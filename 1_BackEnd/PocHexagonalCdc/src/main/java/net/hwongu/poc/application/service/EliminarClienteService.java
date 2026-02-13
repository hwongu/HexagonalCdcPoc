package net.hwongu.poc.application.service;

import net.hwongu.poc.domain.port.out.ClienteRepository;

/**
 * <strong>Rol</strong> Orquestador del caso de uso de eliminacion de cliente
 *
 * <p>
 * Actuo como servicio de aplicacion que coordina la eliminacion de un cliente por id.
 * Recibo el identificador y delego la operacion al puerto de salida {@link ClienteRepository}.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Encapsular el caso de uso y aislar a la capa de entrada de los detalles de persistencia.
 * La eliminacion real depende de la implementacion del repositorio, ya sea Db_OnPremise o Db_Cloud.
 * </p>
 *
 * <strong>Nota</strong> En escenarios CDC, una eliminacion puede replicarse como delete fisico o
 * como borrado logico segun la estrategia del adaptador. La salida por consola es solo para trazabilidad basica.
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public class EliminarClienteService {

    private final ClienteRepository repositorio;

    public EliminarClienteService(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void ejecutar(Integer id) {
        System.out.println("--- Iniciando eliminación de cliente ---");
        repositorio.eliminar(id);
        System.out.println("--- Eliminación finalizada ---");
    }
}