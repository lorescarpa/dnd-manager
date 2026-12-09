import { HttpErrorResponse } from '@angular/common/http';
import { genericMessage, toProblem } from './problem';

describe('toProblem', () => {
  it('reads status, detail and the fields of a validation error', () => {
    const error = new HttpErrorResponse({
      status: 400,
      error: {
        title: 'Bad Request',
        status: 400,
        detail: 'Request validation failed',
        errors: [
          { field: 'email', message: 'must be a well-formed email address' },
          { field: 'password', message: 'size must be between 8 and 32' },
        ],
      },
    });

    expect(toProblem(error)).toEqual({
      status: 400,
      detail: 'Request validation failed',
      fields: ['email', 'password'],
    });
  });

  it('accepts a body that is not a Problem Details', () => {
    expect(
      toProblem(new HttpErrorResponse({ status: 0, error: new ProgressEvent('error') })),
    ).toEqual({
      status: 0,
      detail: undefined,
      fields: [],
    });
  });

  it('rethrows the errors that do not come from HTTP', () => {
    const bug = new TypeError('x is undefined');

    expect(() => toProblem(bug)).toThrow(bug);
  });
});

describe('genericMessage', () => {
  it('tells apart a server that does not answer', () => {
    expect(genericMessage({ status: 0, fields: [] })).toContain('non risponde');
    expect(genericMessage({ status: 500, fields: [] })).toContain('errore imprevisto');
  });
});
