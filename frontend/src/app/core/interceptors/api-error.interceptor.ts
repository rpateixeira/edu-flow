import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

export const apiErrorInterceptor: HttpInterceptorFn = (request, next) =>
  next(request).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        const apiMessage =
          typeof error.error === 'object' &&
          error.error !== null &&
          'message' in error.error &&
          typeof error.error.message === 'string'
            ? error.error.message
            : null;
        const message =
          apiMessage ??
          (error.status === 0
            ? 'Não foi possível conectar à API. Verifique se o backend está em execução.'
            : `A API não conseguiu concluir a operação (HTTP ${error.status}).`);
        return throwError(() => new Error(message));
      }
      return throwError(() => error);
    }),
  );
