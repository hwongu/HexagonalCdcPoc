# 🏦 Hexagonal CDC PoC - Modernización de Legacy

Este repositorio es una **Prueba de Concepto (PoC)** que demuestra una estrategia de modernización de sistemas legacy utilizando **Arquitectura Hexagonal** y un pipeline de **CDC (Change Data Capture)**.

El objetivo es desacoplar la escritura de datos: la aplicación moderna escribe únicamente en una base de datos Cloud (PostgreSQL), y los cambios se replican automáticamente y casi en tiempo real hacia una base de datos Legacy (PostgreSQL) utilizando **Debezium** y **Kafka Connect**.

---

## 🏗️ Arquitectura

El flujo de datos implementa el patrón **Dual Writer** desacoplado, garantizando que el sistema Legacy se mantenga actualizado sin que la aplicación principal tenga que realizar una doble escritura sincrónica.

1.  **Java Application (Hexagonal):** Escribe datos únicamente en la base de datos `Db_Cloud` (Origen).
2.  **Source Connector (Debezium):** Lee el *Write Ahead Log (WAL)* de Postgres y detecta cambios (INSERT, UPDATE, DELETE) a nivel de base de datos.
3.  **Apache Kafka:** Actúa como bus de eventos, transportando los cambios de forma segura y ordenada.
4.  **Sink Connector (JDBC):** Consume los eventos desde Kafka y aplica los cambios en la base de datos `Db_OnPremise` (Destino), transformando los nombres de columnas al esquema legacy.

---

## 🧪 Capacidades de la PoC

La aplicación incluye un orquestador de consola que permite validar los siguientes escenarios de sincronización en tiempo real:

### 1. Replicación de Inserciones
Permite crear nuevos registros en la base de datos moderna (Cloud) y verificar su aparición automática en el sistema Legacy con un ID sincronizado.

### 2. Sincronización de Actualizaciones
Cualquier modificación en los datos (ej. cambio de saldo o razón social) realizada en el sistema moderno se refleja casi instantáneamente en el sistema Legacy.

### 3. Propagación de Eliminaciones (Hard Delete)
El sistema está configurado para manejar eventos de borrado. Al eliminar un registro en el origen, el pipeline procesa la señal (Tombstone) y elimina el registro correspondiente en la base de datos destino.

---

## 🐳 Comandos Docker

Para levantar toda la infraestructura (Zookeeper, Kafka, Connect, Postgres):

docker-compose up -d

Para detener los servicios y eliminar los volúmenes de datos (reset completo):

docker-compose down -v

---

## 🧪 Escenario de Prueba (Demo)

Para validar que el pipeline CDC funciona correctamente, sigue estos pasos en la aplicación:

1.  **Crear en Cloud:**
    * Selecciona la opción **1 (Cloud)**.
    * Usa la opción **2 (Insertar)** para crear un nuevo cliente.
2.  **Verificar en Legacy:**
    * Cambia de repositorio con la opción **5** y selecciona **2 (OnPremise)**.
    * Usa la opción **1 (Listar)**. Verás que el cliente apareció  con un ID > 1000.
3.  **Actualizar:**
    * Vuelve a **Cloud**.
    * Usa la opción **3 (Actualizar)** para modificar el saldo.
    * Verifica en **OnPremise** que el cambio se reflejó.
4.  **Eliminar:**
    * En **Cloud**, usa la opción **4 (Eliminar)**.
    * Verifica en **OnPremise** que el registro ha desaparecido (Soporte DELETE habilitado).

---
## 🛠️ Stack Tecnológico

* **Lenguaje:** Java 21 (Records, Text Blocks, Switch Expressions).
* **Patrón de Diseño:** Arquitectura Hexagonal (Ports & Adapters).
* **Middleware de Mensajería:** Apache Kafka & Zookeeper 7.5.0.
* **Motor CDC:** Debezium PostgreSQL Connector.
* **Integración:** Confluent JDBC Sink Connector.
* **Base de Datos:** PostgreSQL 15 (Instancias Cloud y Legacy).

---

**Author:** [Henry Wong](https://github.com/hwongu)

---

![Java](https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk)
![Docker](https://img.shields.io/badge/Docker-Compose-blue?style=for-the-badge&logo=docker)
![Kafka](https://img.shields.io/badge/Kafka-Debezium-black?style=for-the-badge&logo=apachekafka)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-336791?style=for-the-badge&logo=postgresql)