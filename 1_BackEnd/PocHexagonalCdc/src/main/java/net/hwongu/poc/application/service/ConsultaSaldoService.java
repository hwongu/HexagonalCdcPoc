package net.hwongu.poc.application.service;

import net.hwongu.poc.domain.model.Cliente;
import net.hwongu.poc.domain.port.out.ClienteRepository;

/**
 * <strong>Rol</strong> Orquestador del caso de uso de consulta de saldo
 *
 * <p>
 * Actuo como servicio de aplicacion que coordina la busqueda de un {@link Cliente} por identificador
 * mediante el puerto de salida {@link ClienteRepository}. Para esta POC presento el resultado en consola.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Mantener desacoplada la logica del caso de uso respecto a la tecnologia de persistencia, permitiendo
 * cambiar implementaciones del repositorio sin afectar la capa de aplicacion.
 * </p>
 *
 * <strong>Nota</strong> Para un escenario real se recomienda reemplazar System.out.println por logging
 * y controlar errores en la capa de entrada o mediante un handler de excepciones.
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public class ConsultaSaldoService {

    private final ClienteRepository repositorio;

    public ConsultaSaldoService(ClienteRepository repositorio) {
        this.repositorio = repositorio;
    }

    public Cliente ejecutarConsulta(Integer idCliente) {
        Cliente cliente = repositorio.buscarPorId(idCliente);
        if (cliente != null) {
            System.out.println("Consulta Exitosa:");
            System.out.println(cliente);
        } else {
            System.out.println("Error: Cliente no encontrado en la base de datos.");
        }
        return cliente;
    }

}
