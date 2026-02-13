package net.hwongu.poc;

import net.hwongu.poc.application.service.*;
import net.hwongu.poc.domain.model.Cliente;
import net.hwongu.poc.domain.port.out.ClienteRepository;
import net.hwongu.poc.infrastructure.adapter.database.ClienteRepositoryDbCloud;
import net.hwongu.poc.infrastructure.adapter.database.ClienteRepositoryDbOnPremise;

import java.util.List;
import java.util.Scanner;

/**
 * <strong>Clase principal</strong> Orquestador de la PoC de CDC
 *
 * <p>
 * Actuo como punto de entrada de la aplicacion de consola para demostrar la sincronizacion entre dos bases
 * usando el patron CDC con Debezium. Permito elegir el entorno de trabajo y ejecutar operaciones CRUD
 * a traves de servicios de aplicacion.
 * </p>
 *
 * <p>
 * <strong>Proposito arquitectonico</strong><br>
 * Mantener la interaccion de entrada por consola separada de la logica de negocio.
 * Esta clase solo orquesta el flujo, selecciona la implementacion de {@link ClienteRepository}
 * y delega las operaciones a servicios de aplicacion.
 * </p>
 *
 * <p>
 * <strong>Nota</strong> En esta PoC la base origen es Db_Cloud y la base destino es Db_OnPremise.
 * Las operaciones INSERT, UPDATE y DELETE ejecutadas en Db_Cloud son capturadas por Debezium y publicadas en Kafka.
 * Luego un consumidor aplica esos cambios en Db_OnPremise para mantener sincronizado el esquema legacy.
 * Este main no implementa Debezium ni Kafka, solo ejecuta operaciones y permite validar el estado en ambos entornos.
 * </p>
 *
 * <p>
 * <strong>GitHub</strong> hwongu
 * </p>
 *
 * @author Henry Wong
 */
public class App {

    private static final Scanner scanner = new Scanner(System.in);
    private static ClienteRepository repository;

    // Servicios de Aplicación
    private static CrearClienteService crearService;
    private static ListarClientesService listarService;
    private static ActualizarClienteService actualizarService;
    private static EliminarClienteService eliminarService;

    public static void main(String[] args) {
        System.out.println("=== BIENVENIDO A LA POC DE MODERNIZACIÓN (CDC) ===");
        configurarRepositorio();

        boolean salir = false;
        while (!salir) {
            imprimirMenu();
            String opcion = scanner.nextLine();

            switch (opcion) {
                case "1" -> ejecutarListar();
                case "2" -> ejecutarInsertar();
                case "3" -> ejecutarActualizar();
                case "4" -> ejecutarEliminar();
                case "5" -> configurarRepositorio();
                case "0" -> salir = true;
                default -> System.out.println("Opción no válida.");
            }
        }
        System.out.println("Aplicación finalizada.");
    }

    private static void configurarRepositorio() {
        String sel = "";
        boolean seleccionValida = false;

        while (!seleccionValida) {
            System.out.println("""
                    
                    --- SELECCIONE EL ENTORNO DE TRABAJO ---
                    1. Cloud (Base de Datos Origen - Puerto 5440)
                    2. OnPremise (Base de Datos Destino - Puerto 5441)
                    -----------------------------------------
                    """);
            System.out.print("Elija una opción (1 o 2): ");
            sel = scanner.nextLine();

            if (sel.equals("1") || sel.equals("2")) {
                seleccionValida = true;
            } else {
                System.out.println("Error: Selección no válida. Por favor, ingrese 1 o 2.");
            }
        }

        if (sel.equals("1")) {
            repository = new ClienteRepositoryDbCloud();
            System.out.println("Conectado al entorno: MODERNO (CLOUD)");
        } else {
            repository = new ClienteRepositoryDbOnPremise();
            System.out.println("Conectado al entorno: LEGACY (ON-PREMISE)");
        }

        // Reinyección de dependencias en los servicios
        crearService = new CrearClienteService(repository);
        listarService = new ListarClientesService(repository);
        actualizarService = new ActualizarClienteService(repository);
        eliminarService = new EliminarClienteService(repository);
    }

    private static void imprimirMenu() {
        System.out.println("""
                
                ======= MENÚ DE OPERACIONES =======
                1. Listar Clientes
                2. Insertar Nuevo Cliente
                3. Actualizar Cliente existente
                4. Eliminar Cliente
                5. Cambiar entre Cloud / OnPremise
                0. Salir
                ===================================
                Seleccione una opción: """);
    }

    private static void ejecutarListar() {
        List<Cliente> clientes = listarService.ejecutar();
        if (clientes.isEmpty()) {
            System.out.println("No se encontraron registros.");
        } else {
            System.out.println("\n--- REGISTROS ENCONTRADOS ---");
            System.out.printf("%-10s | %-30s | %-15s%n", "ID", "NOMBRE/RAZÓN SOCIAL", "SALDO");
            System.out.println("-------------------------------------------------------------");
            for (Cliente c : clientes) {
                System.out.printf("%-10d | %-30s | %-15.2f%n", c.getId(), c.getNombre(), c.getSaldo());
            }
        }
    }

    private static void ejecutarInsertar() {
        System.out.print("Ingrese Nombre o Razón Social: ");
        String nombre = scanner.nextLine();
        System.out.print("Ingrese Saldo Inicial: ");
        try {
            Double saldo = Double.valueOf(scanner.nextLine());
            crearService.ejecutar(nombre, saldo);
        } catch (NumberFormatException e) {
            System.err.println("Error: El saldo debe ser un número válido.");
        }
    }

    private static void ejecutarActualizar() {
        try {
            System.out.print("ID del cliente a modificar: ");
            Integer id = Integer.valueOf(scanner.nextLine());
            System.out.print("Nuevo Nombre: ");
            String nombre = scanner.nextLine();
            System.out.print("Nuevo Saldo: ");
            Double saldo = Double.valueOf(scanner.nextLine());
            actualizarService.ejecutar(id, nombre, saldo);
        } catch (NumberFormatException e) {
            System.err.println("Error: Entrada de datos inválida.");
        }
    }

    private static void ejecutarEliminar() {
        try {
            System.out.print("ID del cliente a eliminar: ");
            Integer id = Integer.valueOf(scanner.nextLine());
            eliminarService.ejecutar(id);
        } catch (NumberFormatException e) {
            System.err.println("Error: El ID debe ser un número.");
        }
    }
}