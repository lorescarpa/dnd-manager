import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { RegisterPage } from './register-page';
import { USER, http, provideTestApp, settle, typeInto } from '../../testing/test-helpers';

describe('RegisterPage', () => {
  let fixture: ComponentFixture<RegisterPage>;
  let page: HTMLElement;

  beforeEach(async () => {
    sessionStorage.clear();
    TestBed.configureTestingModule({ providers: provideTestApp() });
    fixture = TestBed.createComponent(RegisterPage);
    page = fixture.nativeElement as HTMLElement;
    await fixture.whenStable();
  });

  afterEach(() => http().verify());

  async function submit(displayName: string, email: string, password: string): Promise<void> {
    const [nameInput, emailInput, passwordInput] = Array.from(page.querySelectorAll('input'));
    typeInto(nameInput, displayName);
    typeInto(emailInput, email);
    typeInto(passwordInput, password);
    page.querySelector('form')!.dispatchEvent(new Event('submit', { cancelable: true }));
    await fixture.whenStable();
  }

  function fieldText(index: number): string {
    return page.querySelectorAll('ui-text-field')[index].textContent ?? '';
  }

  it('checks the limits of the contract before sending', async () => {
    await submit('Gi', 'giulia@example.com', 'corta');

    expect(fieldText(0)).toContain('Almeno 3 caratteri.');
    expect(fieldText(2)).toContain('Almeno 8 caratteri.');
    http().expectNone('/api/auth/register');
  });

  it('registers, logs in with the same credentials and opens the home page', async () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigateByUrl');

    await submit('Giulia', 'giulia@example.com', 'segreta123');
    const register = http().expectOne('/api/auth/register');
    expect(register.request.body).toEqual({
      displayName: 'Giulia',
      email: 'giulia@example.com',
      password: 'segreta123',
    });
    register.flush(USER, { status: 201, statusText: 'Created' });
    await settle();
    const login = http().expectOne('/api/auth/login');
    expect(login.request.body).toEqual({ email: 'giulia@example.com', password: 'segreta123' });
    login.flush({ accessToken: 'token-1', tokenType: 'Bearer' });
    await settle();
    http().expectOne('/api/users/me').flush(USER);
    await settle();

    expect(navigate).toHaveBeenCalledWith('/');
  });

  it('puts the error on the email when it is already registered', async () => {
    await submit('Giulia', 'giulia@example.com', 'segreta123');
    http()
      .expectOne('/api/auth/register')
      .flush(
        { title: 'Conflict', status: 409, detail: 'Email already registered' },
        { status: 409, statusText: 'Conflict' },
      );
    await settle();
    await fixture.whenStable();

    expect(fieldText(1)).toContain('Esiste già un account con questa email.');
    expect(page.querySelector('ui-alert')).toBeNull();
  });

  it('marks the fields rejected by the server', async () => {
    await submit('Giulia', 'giulia@example.com', 'segreta123');
    http()
      .expectOne('/api/auth/register')
      .flush(
        {
          title: 'Bad Request',
          status: 400,
          errors: [{ field: 'displayName', message: 'size must be between 3 and 30' }],
        },
        { status: 400, statusText: 'Bad Request' },
      );
    await settle();
    await fixture.whenStable();

    expect(fieldText(0)).toContain('Valore non accettato.');
  });
});
