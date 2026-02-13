package net.hwongu.poc.application.service;

import net.hwongu.poc.domain.model.Cliente;
import net.hwongu.poc.domain.port.out.ClienteRepository;

/**
 * <strong>Rol</strong> Orquestador del caso de uso de actualizacion de cliente
 *
 * <p>
 * Actuo como servicio de aplicacion que coordina la actualizacion de un {@link Cliente}.
 * Recibo los datos de entrada, construyo el modelo de dominio con el id existente
 * y delego la persistencia al puerto de salida {@link ClienteRepository}.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Mantener la logica del caso de uso separada de los detalles de infraestructura.
 * La capa de entrada no necesita conocer si se actualiza en Db_OnPremise o Db_Cloud,
 * solo invoca este servicio.
 * </p>
 *
 * <strong>Nota</strong> En esta POC el update se provoca construyendo el modelo con un id no nulo.
 * La implementacion del repositorio define la sentencia SQL y la estrategia de persistencia.
 * La salida por consola es solo para trazabilidad basica.
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public class ActualizarClienteService {

    private final ClienteRepository repositorio;

    public ActualizarClienteService(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }

    public void ejecutar(Integer id, String nuevoNombre, Double nuevoSaldo) {
        System.out.println("--- Iniciando actualización de cliente ---");
        // Se construye el modelo con el ID existente para disparar el UPDATE en el adaptador
        Cliente clienteExistente = new Cliente(id, nuevoNombre, nuevoSaldo);
        repositorio.guardar(clienteExistente);
        System.out.println("--- Actualización finalizada ---");
    }
}