import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { passwordsMatchValidator } from '../validators/passwords-match.validator';

/**
 * Pagina de registro. Usa formularios reactivos con validacion de cliente
 * (requerido, longitud minima y coincidencia de contraseñas). La unicidad del
 * nombre la valida el backend; aqui solo se muestra el error que devuelve.
 */
@Component({
  selector: 'app-register',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './register.html',
  styleUrl: './register.css',
})
export class Register {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Indica si hay una peticion en curso (deshabilita el boton). */
  readonly submitting = signal(false);

  /** Mensaje de error devuelto por el backend, si lo hubo. */
  readonly serverError = signal<string | null>(null);

  /** Formulario reactivo de registro. */
  readonly form = new FormGroup(
    {
      username: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required, Validators.minLength(3)],
      }),
      password: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required, Validators.minLength(6)],
      }),
      confirmPassword: new FormControl('', {
        nonNullable: true,
        validators: [Validators.required],
      }),
    },
    { validators: passwordsMatchValidator },
  );

  /** Envia el formulario al backend. */
  submit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.submitting.set(true);
    this.serverError.set(null);

    const { username, password } = this.form.getRawValue();
    this.auth.register({ username, password }).subscribe({
      next: () => this.router.navigate(['/game']),
      error: (error: HttpErrorResponse) => {
        this.serverError.set(this.describeError(error));
        this.submitting.set(false);
      },
    });
  }

  private describeError(error: HttpErrorResponse): string {
    if (error.status === 409) {
      return 'Ese nombre de usuario ya esta en uso.';
    }
    return error.error?.message ?? 'No se pudo completar el registro.';
  }
}
