import { Component, computed, inject, input, signal } from '@angular/core';
import { FormField, FormRoot, email, form, required } from '@angular/forms/signals';
import { Router, RouterLink } from '@angular/router';
import { Alert, Button, TextField } from '@dnd/ui';
import { AuthStore } from '../../core/auth/auth-store';
import { safeReturnUrl } from '../../core/auth/auth.guards';
import { genericMessage, toProblem } from '../../core/http/problem';
import { AuthCard } from './auth-card';

@Component({
  selector: 'dnd-login-page',
  imports: [AuthCard, Alert, Button, TextField, FormField, FormRoot, RouterLink],
  template: `
    <dnd-auth-card heading="Accedi">
      @if (expired() && !formError()) {
        <ui-alert class="mb-4" variant="warning" title="Sessione scaduta"
          >Accedi di nuovo per continuare.</ui-alert
        >
      }
      @if (formError(); as message) {
        <ui-alert class="mb-4" variant="error" title="Accesso non riuscito">{{ message }}</ui-alert>
      }
      <form class="grid gap-4" [formRoot]="loginForm">
        <ui-text-field
          label="Email"
          type="email"
          autocomplete="email"
          [formField]="loginForm.email"
        />
        <ui-text-field
          label="Password"
          type="password"
          autocomplete="current-password"
          [formField]="loginForm.password"
        />
        <button
          uiButton
          type="submit"
          class="mt-2"
          [loading]="loginForm().submitting()"
          [disabled]="loginForm().submitting()"
        >
          Accedi
        </button>
      </form>
      <p authFooter class="mt-4 text-center text-fg-muted">
        Non hai un account?
        <a
          class="font-semibold text-primary-soft underline-offset-2 hover:underline"
          routerLink="/register"
          >Registrati</a
        >
      </p>
    </dnd-auth-card>
  `,
})
export class LoginPage {
  private readonly store = inject(AuthStore);
  private readonly router = inject(Router);

  /** Query parameters, bound by withComponentInputBinding. */
  readonly returnUrl = input<string>();
  readonly expired = input(false, {
    transform: (value: unknown) => value === true || value === 'true',
  });

  private readonly model = signal({ email: '', password: '' });
  protected readonly loginForm = form(
    this.model,
    (path) => {
      required(path.email, { message: "Inserisci l'email." });
      email(path.email, { message: 'Inserisci un indirizzo email valido.' });
      required(path.password, { message: 'Inserisci la password.' });
    },
    {
      submission: {
        action: async (fields) => {
          const { email, password } = fields().value();
          try {
            await this.store.login(email, password);
          } catch (error) {
            const problem = toProblem(error);
            const message =
              problem.status === 401 || problem.status === 400
                ? 'Email o password non validi.'
                : genericMessage(problem);
            return { kind: 'server', message, fieldTree: fields };
          }
          await this.router.navigateByUrl(safeReturnUrl(this.returnUrl()));
          return undefined;
        },
        onInvalid: (fields) => fields().errorSummary()[0]?.fieldTree().focusBoundControl(),
      },
    },
  );

  /** Errors of the whole form (not of a field): the API answer. */
  protected readonly formError = computed(
    () =>
      this.loginForm()
        .errors()
        .find((error) => error.kind === 'server')?.message,
  );
}
