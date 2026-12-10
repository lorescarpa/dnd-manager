import { Routes } from '@angular/router';
import { authGuard, guestGuard } from './core/auth/auth.guards';
import { unsavedChangesGuard } from './core/navigation/unsaved-changes.guard';

export const routes: Routes = [
  {
    path: 'login',
    title: 'Accedi · D&D Manager',
    canMatch: [guestGuard],
    loadComponent: () => import('./features/auth/login-page').then((m) => m.LoginPage),
  },
  {
    path: 'register',
    title: 'Registrati · D&D Manager',
    canMatch: [guestGuard],
    loadComponent: () => import('./features/auth/register-page').then((m) => m.RegisterPage),
  },
  {
    path: 'credits',
    title: 'Crediti · D&D Manager',
    loadComponent: () => import('./features/credits/credits-page').then((m) => m.CreditsPage),
  },
  {
    path: '',
    canMatch: [authGuard],
    loadComponent: () => import('./layout/shell').then((m) => m.Shell),
    children: [
      {
        path: '',
        title: 'I miei personaggi · D&D Manager',
        loadComponent: () =>
          import('./features/characters/character-list-page').then((m) => m.CharacterListPage),
      },
      {
        path: 'characters/new',
        title: 'Nuovo personaggio · D&D Manager',
        canDeactivate: [unsavedChangesGuard],
        loadComponent: () =>
          import('./features/characters/character-form-page').then((m) => m.CharacterFormPage),
      },
      {
        path: 'characters/:id/edit',
        title: 'Modifica personaggio · D&D Manager',
        canDeactivate: [unsavedChangesGuard],
        loadComponent: () =>
          import('./features/characters/character-form-page').then((m) => m.CharacterFormPage),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
