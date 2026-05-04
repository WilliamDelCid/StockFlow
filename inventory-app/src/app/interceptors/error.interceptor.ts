import { HttpInterceptorFn, HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { throwError } from 'rxjs';
import { catchError } from 'rxjs/operators';
import { ToastService } from '../services/toast.service';
import { ErrorResponse } from '../models/error.model';

export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const toastService = inject(ToastService);

  return next(req).pipe(
    catchError((error: HttpErrorResponse) => {
      let message = 'Ha ocurrido un error inesperado';

      if (error.error) {
        const errorBody = error.error as ErrorResponse;
        if (errorBody.message) {
          message = errorBody.message;
        } else if (typeof error.error === 'string') {
          message = error.error;
        }
      } else if (error.message) {
        message = error.message;
      }

      toastService.show(message, 'error');
      return throwError(() => new Error(message));
    })
  );
};
