import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { LoginPage } from './login-page';
import { AuthStore } from '../../core/auth/auth-store';
import {
  UNAUTHORIZED,
  USER,
  http,
  provideTestApp,
  settle,
  typeInto,
} from '../../testing/test-helpers';

describe('LoginPage', () => {
  let fixture: ComponentFixture<LoginPage>;
  let page: HTMLElement;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: provideTestApp() });
    fixture = TestBed.createComponent(LoginPage);
    page = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  afterEach(() => http().verify());

  function inputs(): HTMLInputElement[] {
    return Array.from(page.querySelectorAll('input'));
  }

  async function submit(email: string, password: string): Promise<void> {
    const [emailInput, passwordInput] = inputs();
    typeInto(emailInput, email);
    typeInto(passwordInput, password);
    page.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));
    await fixture.whenStable();
  }

  async function answerLogin(): Promise<void> {
    http().expectOne('/api/auth/login').flush({ accessToken: 'token-1', tokenType: 'Bearer' });
    await settle();
    http().expectOne('/api/users/me').flush(USER);
    await settle();
    await fixture.whenStable();
  }

  it('has labelled fields with the right autocomplete', () => {
    const [emailInput, passwordInput] = inputs();

    expect(page.querySelector('h1')?.textContent).toContain('Accedi');
    expect(emailInput.type).toBe('email');
    expect(emailInput.getAttribute('autocomplete')).toBe('email');
    expect(passwordInput.type).toBe('password');
    expect(passwordInput.getAttribute('autocomplete')).toBe('current-password');
    expect(page.querySelector(`label[for="${emailInput.id}"]`)?.textContent).toContain('Email');
  });

  it('does not send an invalid form and focuses the first wrong field', async () => {
    await submit('non-una-email', '');

    expect(page.textContent).toContain('Inserisci un indirizzo email valido.');
    expect(page.textContent).toContain('Inserisci la password.');
    expect(document.activeElement).toBe(inputs()[0]);
    http().expectNone('/api/auth/login');
  });

  it('logs in and opens the home page', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');

    await submit('giulia@example.com', 'segreta123');
    await answerLogin();

    expect(TestBed.inject(AuthStore).user()).toEqual(USER);
    expect(navigate).toHaveBeenCalledWith('/');
  });

  it('goes back to the page that asked for the login', async () => {
    fixture.componentRef.setInput('returnUrl', '/characters/42');
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');

    await submit('giulia@example.com', 'segreta123');
    await answerLogin();

    expect(navigate).toHaveBeenCalledWith('/characters/42');
  });

  it('ignores a returnUrl to another site', async () => {
    fixture.componentRef.setInput('returnUrl', '//evil.example');
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');

    await submit('giulia@example.com', 'segreta123');
    await answerLogin();

    expect(navigate).toHaveBeenCalledWith('/');
  });

  it('shows an alert in Italian for wrong credentials', async () => {
    await submit('giulia@example.com', 'sbagliata');
    http()
      .expectOne('/api/auth/login')
      .flush(
        { title: 'Unauthorized', status: 401, detail: 'Invalid email or password' },
        UNAUTHORIZED,
      );
    await settle();
    await fixture.whenStable();

    const alert = page.querySelector('ui-alert[role="alert"]');
    expect(alert?.textContent).toContain('Email o password non validi.');
    expect(page.textContent).not.toContain('Invalid email or password');
  });

  it('says when the server does not answer', async () => {
    await submit('giulia@example.com', 'segreta123');
    http().expectOne('/api/auth/login').error(new ProgressEvent('error'), { status: 0 });
    await settle();
    await fixture.whenStable();

    expect(page.querySelector('ui-alert')?.textContent).toContain('Il server non risponde');
  });

  it('explains why the user is back to the login after a 401', async () => {
    fixture.componentRef.setInput('expired', 'true');
    await fixture.whenStable();

    expect(page.querySelector('ui-alert[role="status"]')?.textContent).toContain(
      'Sessione scaduta',
    );
  });
});
