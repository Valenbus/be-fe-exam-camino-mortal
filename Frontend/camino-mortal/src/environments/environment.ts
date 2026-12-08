/**
 * Configuracion de entorno por defecto (desarrollo).
 *
 * apiBaseUrl apunta al backend de Spring Boot levantado localmente. Para produccion
 * se reemplaza por environment.production.ts mediante fileReplacements en angular.json.
 */
export const environment = {
  production: false,
  apiBaseUrl: 'http://localhost:8080/api',
};
