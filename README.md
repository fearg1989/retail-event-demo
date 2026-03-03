# 🚀 Retail Event-Driven Demo

[![Java Version](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.11-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Architecture](https://img.shields.io/badge/Architecture-Hexagonal-blue.svg)](#-arquitectura)

Un MVP diseñado para demostrar una arquitectura de microservicios moderna, reactiva y asíncrona aplicada al sector retail. Este proyecto utiliza **Java 21 Virtual Threads** y **Arquitectura Hexagonal** para gestionar flujos de pedidos con alta concurrencia y desacoplamiento total de infraestructura.

---

## 🏗️ Arquitectura y Principios de Diseño

Este proyecto sigue los principios de **Clean Architecture** y **DDD (Domain-Driven Design)** para garantizar que la lógica de negocio permanezca pura e independiente de agentes externos.

- **Arquitectura Hexagonal**: Separación clara entre el núcleo de negocio (Domain/Application) y los detalles técnicos (Infrastructure/Adapters).
- **Event-Driven**: Comunicación asíncrona mediante eventos internos de Spring, permitiendo un flujo reactivo:
  `OrderCreated` → `StockReserved` → `PaymentConfirmed` → `OrderCompleted`.
- **Java 21 Virtual Threads**: Configurado para manejar miles de ejecuciones concurrentes sin penalización de recursos, ideal para entornos retail de alta demanda.
- **Inmutabilidad**: Uso intensivo de `Records` y `Sealed Classes` para garantizar la integridad de los datos en el flujo de eventos.

---

## 🛠️ Tecnologías

- **Java 21**: Virtual Threads, Pattern Matching, Records.
- **Spring Boot 3.5.11**: Web, Actuator, Events.
- **Lombok**: Reducción de boilerplate.
- **JUnit 5 & AssertJ**: Pruebas unitarias e integración profesional.

---

## ⚙️ Configuración y Ejecución

### Requisitos Previos

- **JDK 21** o superior.
- **Maven 3.9+** (o usar el `mvnw` incluido).

### Levantar la Aplicación

Clona el repositorio y ejecuta:

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`.

### Endpoints Principales

- **Simular Pedidos**: `POST /api/simulation/start?count=10` (Inicia una ráfaga de pedidos asíncronos).
- **Estado de Pedidos**: `GET /api/orders` (Lista el estado actual de los pedidos procesados).
- **Salud del Sistema**: `GET /actuator/health` (Estado de salud y métricas).

---

## 🧪 Estrategia de Pruebas

El proyecto incluye una suite de pruebas que valida tanto la lógica aislada como la integración asíncrona:

```bash
./mvnw test
```

- **Unit Tests**: Validan los casos de uso y reglas de dominio.
- **Integration Tests**: Utilizan `CountDownLatch` para verificar que la cadena completa de eventos asíncronos se completa correctamente bajo carga simulada.

---

## 👔 Pitch de Venta (Tech Lead)

Este proyecto ha sido diseñado pensando en la **escalabilidad real**. Algunos puntos clave para una defensa técnica:
- **Desacoplamiento**: Cambiar el motor de persistencia o el bus de eventos (ej. a Kafka o AWS EventBridge) solo requiere añadir un adaptador, sin modificar una sola línea de código de negocio.
- **Performance**: Gracias a los Virtual Threads, el sistema escala verticalmente de forma eficiente, manejando picos de demanda retail sin saturar el pool de hilos del servidor.
- **Mantenibilidad**: La estructura de carpetas y la inversión de dependencia facilitan el trabajo en equipo paralelo y reducen la deuda técnica.
