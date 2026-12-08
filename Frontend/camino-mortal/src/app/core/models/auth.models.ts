/**
 * Modelos de autenticacion (reflejan los DTO del backend).
 */

/** Peticion de registro. */
export interface RegisterRequest {
  username: string;
  password: string;
}

/** Peticion de inicio de sesion. */
export interface LoginRequest {
  username: string;
  password: string;
}

/** Respuesta de autenticacion: token y nombre de usuario. */
export interface AuthResponse {
  token: string;
  username: string;
}
