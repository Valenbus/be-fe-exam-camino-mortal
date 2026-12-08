# Camino Mortal - Backend

Backend del juego de tablero "Camino Mortal".

## Stack

- Java 21
- Spring Boot 4.1 (Spring Framework 7 / Spring Security 7)
- Base de datos H2 (en memoria)
- Maven (con wrapper `mvnw`)
- JaCoCo (cobertura, umbral obligatorio 80%)

## Como ejecutar

```bash
# Levantar el servidor (puerto 8080)
./mvnw spring-boot:run        # Linux/Mac
mvnw.cmd spring-boot:run      # Windows

# Empaquetar y correr el jar
./mvnw clean package
java -jar target/camino-mortal-0.0.1-SNAPSHOT.jar
```

- API base: `http://localhost:8080/api`
- Consola H2 (solo dev): `http://localhost:8080/h2-console`
  (JDBC URL `jdbc:h2:mem:caminomortal`, usuario `sa`, sin contraseña)

## Tests y cobertura

```bash
./mvnw verify
```

Genera el reporte de cobertura en `target/site/jacoco/index.html` y **falla el build
si la cobertura de lineas es menor al 80%** global (regla obligatoria) y al 95% por
clase (exigencia adicional autoimpuesta). Actualmente: **115 tests, ~99.9% de cobertura**
de lineas (clase mas baja 95.45%).

## Arquitectura y patrones de diseño

La logica de negocio vive en el dominio (`com.caminomortal.game.domain`), como POJOs
puros sin dependencias de Spring/JPA, lo que la hace testeable sin contexto.

- **Strategy + Registry** (`game.domain.tile`): una clase de efecto por tipo de casilla
  (`TileEffect`) registrada automaticamente en `TileEffectRegistry`. Agregar un terreno
  nuevo = agregar un enum + una clase `@Component`, sin tocar el resto (Open/Closed).
- **Strategy + Template Method** (`game.domain.combat`): `AbstractDiceCombat` define el
  algoritmo comun; `PathCombatResolver` y `WardenDuelResolver` lo especializan.
- **Strategy** (`game.domain.bot`): `BotStrategy` decide la jugada de los bots (luchador
  y dados), que usan el mismo motor que el humano.
- **Dados de caras personalizadas** (`game.domain.dice`): `Die`, `PathDie` y `BattleDie`
  modelan los huesos sagrados (caras arbitrarias y repetidas). El clan que mueve elige el
  dado de camino y, como atacante, el de pelea (`DiceChoice`); incorporar un dado nuevo es
  implementar `Die`, sin tocar el lanzador ni los combates (Open/Closed).
- **State** (`GamePhase`): fases SETUP / ROLL_ORDER / IN_PROGRESS / FINISHED que
  determinan que acciones son validas en cada momento.
- **Observer** (`game.domain.event`): `GameEventSink` publica el relato de cada ronda.
- **Factory** (`GameFactory`, `BoardFactory`), **Repository** (usuarios en H2).
- **Dado inyectable** (`DiceRoller`): permite tests deterministas (`QueueDiceRoller`).

Persistencia: solo los usuarios se guardan en H2 (JPA). Las partidas viven en memoria
(`GameSessionRegistry`) para mantener el dominio limpio.

## API REST

| Metodo | Ruta | Auth | Descripcion |
|--------|------|------|-------------|
| POST | `/api/auth/register` | no | Registro (usuario unico + password). Devuelve token JWT. |
| POST | `/api/auth/login` | no | Login. Devuelve token JWT. |
| POST | `/api/games` | si | Crea una partida (body `{ "clan": "LIU_KANG" }`). |
| GET | `/api/games/{id}` | si | Estado de la partida. |
| POST | `/api/games/{id}/turns` | si | Juega un turno (body `{ "fighterId": "LIU_KANG-1", "pathDie": "D6", "battleDie": "D4" }`; `pathDie` y `battleDie` son opcionales). |

Las rutas protegidas requieren la cabecera `Authorization: Bearer <token>`.

## Decisiones de interpretacion

La consigna deja algunos puntos abiertos al introducir los dados de caras
personalizadas (Parcial 2). Estas son las lecturas adoptadas, todas conservadoras y
fieles al texto:

1. **Quien elige el dado de camino.** El Parcial 2 solo fija explicitamente que el
   *atacante* elige el dado de *pelea*. Para el *movimiento* el texto no asigna dueño,
   asi que **elige el clan que juega su turno** (`DiceChoice.pathDie`), y esa eleccion
   rige toda la cadena de ese turno (incluido el escape del pantano del vencedor).
2. **Sorteo del destino y desempate final.** No hay un clan "que mueve", por lo que no
   hay un elector natural del dado de camino. Se usa un **dado uniforme neutro de 6
   caras** (`GameConstants.DESTINY_DIE_SIDES`), equivalente al dado de camino simple
   original, con re-tiradas entre empatados hasta romper el empate.
3. **Cierre de la guerra prolongada.** La consigna dice que, si nadie vence al Warden,
   gana quien conserve mas vidas (luego luchador mas avanzado, luego una tirada). Se
   implementa fielmente ese orden de desempate y se agrega un **tope de rondas
   configurable** (`app.game.max-rounds`, por defecto 200) como red de seguridad para
   garantizar la terminacion; el cierre tambien ocurre apenas queda un solo clan en pie.
