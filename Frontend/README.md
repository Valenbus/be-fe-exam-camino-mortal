# Camino Mortal - Frontend

Frontend del juego "Camino Mortal". El proyecto Angular esta en `camino-mortal/`.

## Stack

- Angular 21 (componentes standalone, signals, control-flow `@if`/`@for`)
- Formularios reactivos (registro y login)
- HttpClient (toda la comunicacion con el backend) + interceptor para el token Bearer
- CSS plano con tokens de tema (sin librerias de UI)

## Como ejecutar

```bash
cd camino-mortal
npm install        # solo la primera vez
ng serve           # http://localhost:4200
```

Requiere el backend corriendo en `http://localhost:8080` (ver `Backend/README.md`).
La URL del backend se configura en `src/environments/environment.ts` (`apiBaseUrl`).

## Build de produccion

```bash
cd camino-mortal
ng build
```

## Estructura

```
src/app/
  core/            # singletons sin UI
    config/        # API_BASE_URL (InjectionToken)
    models/        # tipos que reflejan los DTO del backend
    services/      # AuthService, GameService (HttpClient)
    guards/        # authGuard (protege /game)
    interceptors/  # authInterceptor (Bearer + manejo de 401)
  features/
    auth/          # login y register (formularios reactivos) + validador de contraseñas
    game/          # game-page (contenedor) + componentes (board, lives-panel,
                   #   fighter-picker, event-log)
```

El frontend es solo presentacion: no contiene reglas del juego. Recibe el estado del
backend, lo muestra y envia la eleccion del jugador (que luchador mover).

## Flujo de uso

1. Registrarse (usuario unico + contraseña).
2. Iniciar sesion.
3. Elegir un clan; se juega contra 3 clanes controlados por la maquina.
4. En cada turno, elegir el dado de camino (d3/d4/d6/d8) y el de pelea (d4/d6/d8) y un
   luchador para mover. El backend resuelve el movimiento, los combates y los turnos de
   los bots, y devuelve el nuevo estado + el relato.
5. La casilla 30 (el End) es un espejo: si el movimiento la supera, rebota y retrocede;
   el duelo solo se desata al caer exactamente en ella.
6. Gana quien derrota al Warden, guardian del End (o, si nadie lo logra, por vidas/avance).
