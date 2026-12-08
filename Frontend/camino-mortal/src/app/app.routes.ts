import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

/**
 * Rutas de la aplicacion. Las paginas se cargan de forma diferida (lazy) y la ruta
 * del juego esta protegida por el guard de autenticacion.
 */
export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'login' },
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login').then((m) => m.Login),
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/register/register').then((m) => m.Register),
  },
  {
    path: 'game',
    canActivate: [authGuard],
    loadComponent: () => import('./features/game/game-page/game-page').then((m) => m.GamePage),
  },
  { path: '**', redirectTo: 'login' },
];
