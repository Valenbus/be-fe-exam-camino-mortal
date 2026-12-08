import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

/**
 * Validador a nivel de grupo: comprueba que la contraseña y su confirmacion coincidan.
 * Marca el error {@code passwordsMismatch} en el grupo cuando difieren.
 */
export const passwordsMatchValidator: ValidatorFn = (
  group: AbstractControl,
): ValidationErrors | null => {
  const password = group.get('password')?.value;
  const confirmPassword = group.get('confirmPassword')?.value;
  return password === confirmPassword ? null : { passwordsMismatch: true };
};
