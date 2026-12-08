import { InjectionToken } from '@angular/core';

/**
 * Token de inyeccion para la URL base de la API del backend.
 *
 * Los servicios lo inyectan en lugar de importar el archivo de entorno directamente,
 * lo que los desacopla del mecanismo de build y facilita su testeo.
 */
export const API_BASE_URL = new InjectionToken<string>('API_BASE_URL');
