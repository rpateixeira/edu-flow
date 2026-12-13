import { AbstractControl, ValidationErrors, ValidatorFn } from '@angular/forms';

export const futureDateValidator: ValidatorFn = (
  control: AbstractControl,
): ValidationErrors | null => {
  const value = control.value;
  const date =
    value instanceof Date
      ? new Date(value.getFullYear(), value.getMonth(), value.getDate())
      : typeof value === 'string' && value
        ? new Date(`${value.slice(0, 10)}T00:00:00`)
        : null;
  if (!date || Number.isNaN(date.getTime())) {
    return null;
  }

  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return date > today ? { futureDate: true } : null;
};
