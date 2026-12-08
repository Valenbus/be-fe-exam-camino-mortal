import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { API_BASE_URL } from '../config/api.config';
import { AuthResponse, LoginRequest, RegisterRequest } from '../models/auth.models';

const TOKEN_KEY = 'cm_token';
const USERNAME_KEY = 'cm_username';

/**
 * Servicio de autenticacion. Habla con el backend mediante HttpClient y mantiene el
 * token en localStorage + en una signal para que el resto de la app reaccione.
 *
 * No contiene logica de negocio del juego: solo registro, login, logout y custodia
 * del token.
 */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = inject(API_BASE_URL);

  /** Token actual (se inicializa desde localStorage para sobrevivir a recargas). */
  private readonly token = signal<string | null>(localStorage.getItem(TOKEN_KEY));

  /** Nombre del usuario autenticado. */
  readonly username = signal<string | null>(localStorage.getItem(USERNAME_KEY));

  /** True si hay un token guardado (lo consumen el guard y el interceptor). */
  readonly isAuthenticated = computed(() => this.token() !== null);

  /**
   * Registra un nuevo usuario y guarda el token recibido.
   *
   * @param request datos de registro
   * @return la respuesta de autenticacion
   */
  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/auth/register`, request)
      .pipe(tap((response) => this.storeSession(response)));
  }

  /**
   * Inicia sesion y guarda el token recibido.
   *
   * @param request credenciales
   * @return la respuesta de autenticacion
   */
  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http
      .post<AuthResponse>(`${this.baseUrl}/auth/login`, request)
      .pipe(tap((response) => this.storeSession(response)));
  }

  /** Cierra la sesion y limpia el token. */
  logout(): void {
    this.token.set(null);
    this.username.set(null);
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USERNAME_KEY);
  }

  /** @return el token actual, para que el interceptor lo adjunte. */
  getToken(): string | null {
    return this.token();
  }

  private storeSession(response: AuthResponse): void {
    this.token.set(response.token);
    this.username.set(response.username);
    localStorage.setItem(TOKEN_KEY, response.token);
    localStorage.setItem(USERNAME_KEY, response.username);
  }
}
