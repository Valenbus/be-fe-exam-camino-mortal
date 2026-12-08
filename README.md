# Camino Mortal

> Parcial de **Programación III** · Tecnicatura Universitaria en Programación, UTN FRC (2026). Trabajo individual.

Juego de tablero por turnos con backend y frontend propios. Cada jugador elige un clan de luchadores y avanza por un camino tirando dados de caras personalizadas. En el recorrido hay casillas con efectos (como el pantano), combates entre clanes y un Guardián (Warden) al que hay que vencer. Los rivales son bots que usan el mismo motor de juego, y la partida se ve en un tablero animado.

## Diseño

- Toda la lógica de negocio está en el backend, en un dominio puro sin dependencias de Spring.
- Patrones aplicados: **Strategy** (efectos de casillas, combates y bots), **Template Method** (combates con dados), **State** (fases de la partida), **Observer** (relato de cada ronda), **Factory** y **Repository**.
- Agregar una casilla o un dado nuevo no obliga a tocar el código existente (principio abierto/cerrado).
- Registro e inicio de sesión con JWT.
- Cobertura de tests del backend de al menos 80%, medida con JaCoCo.

## Tecnologías

| Capa | Stack |
|---|---|
| Backend | Java 21, Spring Boot 4.1, Spring Security (JWT), H2, JaCoCo |
| Frontend | Angular 21 |

## Cómo ejecutarlo

```bash
cd Backend && ./mvnw spring-boot:run          # API en http://localhost:8080/api
cd Frontend/camino-mortal && npm install && npm start
```

Más detalle del backend (API, decisiones de diseño y tests) en [`Backend/README.md`](Backend/README.md).

---

## Aclaraciones de la cátedra

### Stack Tecnológico

El proyecto deberá desarrollarse utilizando:

- **Backend:** Java 21 y Spring Boot 4.x o superior.
- **Frontend:** Angular 21.
- **Base de datos:** H2.

El stack solicitado es de cumplimiento obligatorio. No se aceptarán otras bases de datos para la entrega.

### Cumplimiento Funcional

La solución deberá cumplir **funcionalmente con todos los requerimientos especificados en la consigna**.

Una implementación que no satisfaga los requisitos funcionales será considerada **desaprobada**, independientemente de la calidad técnica de la solución.

### Diseño y Escalabilidad

Se evaluará especialmente la capacidad de evolución y mantenimiento de la solución.

Dado que existen y podrían existir futuras variantes del juego, la arquitectura deberá permitir:

- Incorporar nuevas reglas con el menor impacto posible sobre el código existente.
- Extender funcionalidades sin necesidad de modificar componentes ya implementados.
- Mantener una clara separación de responsabilidades.
- Facilitar el mantenimiento y la escalabilidad del sistema.

Se valorará el uso adecuado de **patrones de diseño**, principalmente en el backend, así como la aplicación de principios de diseño orientado a objetos y buenas prácticas de arquitectura.

### Distribución de Responsabilidades

La lógica de negocio deberá residir principalmente en el **backend**.

El frontend deberá limitarse a responsabilidades de presentación, interacción con el usuario y consumo de APIs. No se permitirá concentrar lógica de negocio significativa en Angular con el objetivo de simplificar la implementación del backend.

### Cobertura de Tests

El backend deberá contar con un **mínimo obligatorio del 80% de cobertura de código**, considerando la totalidad de las clases que formen parte de la solución.

No se aceptarán mediciones parciales ni exclusiones injustificadas para alcanzar el porcentaje requerido.

**Un proyecto que no alcance el 80% de cobertura en el backend será considerado desaprobado.**
