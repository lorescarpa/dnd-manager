import { HttpErrorResponse } from '@angular/common/http';

/** Problem Details (RFC 9457) of an API error; status 0 when the server did not answer. */
export interface Problem {
  status: number;
  detail?: string;
  /** Field errors of a 400, with the field names of the request. */
  fields: string[];
}

export function toProblem(error: unknown): Problem {
  if (!(error instanceof HttpErrorResponse)) {
    throw error;
  }
  const body: unknown = error.error;
  const detail = isRecord(body) && typeof body['detail'] === 'string' ? body['detail'] : undefined;
  const errors = isRecord(body) && Array.isArray(body['errors']) ? body['errors'] : [];
  const fields = errors
    .map((item: unknown) =>
      isRecord(item) && typeof item['field'] === 'string' ? item['field'] : null,
    )
    .filter((field): field is string => field !== null);
  return { status: error.status, detail, fields };
}

/** Message for the errors with no specific handling (the API messages are in English). */
export function genericMessage(problem: Problem): string {
  return problem.status === 0
    ? 'Il server non risponde. Controlla la connessione e riprova.'
    : 'Si è verificato un errore imprevisto. Riprova tra poco.';
}

function isRecord(value: unknown): value is Record<string, unknown> {
  return typeof value === 'object' && value !== null;
}
