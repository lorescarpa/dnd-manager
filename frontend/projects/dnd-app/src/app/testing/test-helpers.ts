import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Component, EnvironmentProviders, Provider } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { Routes, provideRouter, withComponentInputBinding } from '@angular/router';
import { User, provideApi } from '../api';
import { authInterceptor } from '../core/auth/auth.interceptor';
import { API_BASE_PATH } from '../core/http/api-base-path';

@Component({ template: '' })
export class Blank {}

export const USER: User = {
  id: '3f0b8a52-8d1c-4c1e-9a7e-1d2b3c4d5e6f',
  email: 'giulia@example.com',
  displayName: 'Giulia',
  createdAt: '2026-12-01T10:00:00Z',
};

/** HTTP client with the auth interceptor and the testing backend, the API under /api. */
export function provideTestApp(routes: Routes = []): (Provider | EnvironmentProviders)[] {
  return [
    provideRouter(
      [
        { path: '', component: Blank },
        { path: 'login', component: Blank },
        ...routes,
        { path: '**', component: Blank },
      ],
      withComponentInputBinding(),
    ),
    provideHttpClient(withInterceptors([authInterceptor])),
    provideHttpClientTesting(),
    provideApi(API_BASE_PATH),
  ];
}

export function http(): HttpTestingController {
  return TestBed.inject(HttpTestingController);
}

/** Lets the pending promises and timers run (e.g. the request after an awaited one). */
export function settle(): Promise<void> {
  return new Promise((resolve) => setTimeout(resolve));
}

export function typeInto(input: HTMLInputElement, value: string): void {
  input.value = value;
  input.dispatchEvent(new Event('input'));
  input.dispatchEvent(new Event('blur'));
}

export const UNAUTHORIZED = { status: 401, statusText: 'Unauthorized' };

/** jsdom has no showModal(): open and close by the attribute, with the close event. */
export function installDialogPolyfill(): void {
  const prototype = HTMLDialogElement.prototype;
  prototype.showModal ??= function (this: HTMLDialogElement) {
    this.setAttribute('open', '');
  };
  prototype.close ??= function (this: HTMLDialogElement) {
    this.removeAttribute('open');
    this.dispatchEvent(new Event('close'));
  };
}
