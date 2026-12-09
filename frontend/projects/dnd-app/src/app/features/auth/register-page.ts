import { Component, computed, inject, signal } from '@angular/core';
import {
  FormField,
  FormRoot,
  email,
  form,
  maxLength,
  minLength,
  required,
} from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { Alert, Button, TextField } from '@dnd/ui';
import { firstValueFrom } from 'rxjs';
import { AuthService } from '../../api';
import { AuthStore } from '../../core/auth/auth-store';
import { genericMessage, toProblem } from '../../core/http/problem';
import { AuthCard } from './auth-card';

/** Limits of RegisterRequest in docs/api.yaml. */
const PASSWORD_MIN = 8;
const PASSWORD_MAX = 32;
const NAME_MIN = 3;
const NAME_MAX = 30;

type RegisterField = 'email' | 'password' | 'displayName';

@Component({
  selector: 'dnd-register-page',
  imports: [AuthCard, Alert, Button, TextField, FormField, FormRoot, RouterLink],
  template: `
    <dnd-auth-card heading="Crea un account">
      @if (formError(); as message) {
        <ui-alert class="mb-4" variant="error" title="Registrazione non riuscita">{{
          message
        }}</ui-alert>
      }
      <form class="grid gap-4" [formRoot]="registerForm">
        <ui-text-field
          label="Nome visualizzato"
          autocomplete="nickname"
          hint="Lo vedono gli altri giocatori e il DM."
          [formField]="registerForm.displayName"
        />
        <ui-text-field
          label="Email"
          type="email"
          autocomplete="email"
          [formField]="registerForm.email"
        />
        <ui-text-field
          label="Password"
          type="password"
          autocomplete="new-password"
          hint="Da 8 a 32 caratteri."
          [formField]="registerForm.password"
        />
        <button
          uiButton
          type="submit"
          class="mt-2"
          [loading]="registerForm().submitting()"
          [disabled]="registerForm().submitting()"
        >
          Registrati
        </button>
      </form>
      <p authFooter class="mt-4 text-center text-fg-muted">
        Hai già un account?
        <a
          class="font-semibold text-primary-soft underline-offset-2 hover:underline"
          routerLink="/login"
          >Accedi</a
        >
      </p>
    </dnd-auth-card>
  `,
})
export class RegisterPage {
  private readonly auth = inject(AuthService);
  private readonly store = inject(AuthStore);
  private readonly router = inject(Router);

  private readonly model = signal({ displayName: '', email: '', password: '' });
  protected readonly registerForm = form(
    this.model,
    (path) => {
      required(path.displayName, { message: 'Inserisci il nome visualizzato.' });
      minLength(path.displayName, NAME_MIN, { message: `Almeno ${NAME_MIN} caratteri.` });
      maxLength(path.displayName, NAME_MAX, { message: `Al massimo ${NAME_MAX} caratteri.` });
      required(path.email, { message: "Inserisci l'email." });
      email(path.email, { message: 'Inserisci un indirizzo email valido.' });
      required(path.password, { message: 'Inserisci la password.' });
      minLength(path.password, PASSWORD_MIN, { message: `Almeno ${PASSWORD_MIN} caratteri.` });
      maxLength(path.password, PASSWORD_MAX, { message: `Al massimo ${PASSWORD_MAX} caratteri.` });
    },
    {
      submission: {
        action: async (fields) => {
          const request = fields().value();
          try {
            await firstValueFrom(this.auth.register({ registerRequest: request }));
          } catch (error) {
            const problem = toProblem(error);
            if (problem.status === 409) {
              return {
                kind: 'server',
                message: 'Esiste già un account con questa email.',
                fieldTree: fields.email,
              };
            }
            const invalid = problem.fields.filter(isRegisterField);
            if (problem.status === 400 && invalid.length > 0) {
              return invalid.map((field) => ({
                kind: 'server',
                message: 'Valore non accettato.',
                fieldTree: fields[field],
              }));
            }
            return { kind: 'server', message: genericMessage(problem), fieldTree: fields };
          }
          // The registration returns no token: log in with the same credentials.
          try {
            await this.store.login(request.email, request.password);
          } catch {
            await this.router.navigate(['/login']);
            return undefined;
          }
          await this.router.navigateByUrl('/');
          return undefined;
        },
        onInvalid: (fields) => fields().errorSummary()[0]?.fieldTree().focusBoundControl(),
      },
    },
  );

  protected readonly formError = computed(
    () =>
      this.registerForm()
        .errors()
        .find((error) => error.kind === 'server')?.message,
  );
}

function isRegisterField(field: string): field is RegisterField {
  return field === 'email' || field === 'password' || field === 'displayName';
}
