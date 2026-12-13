import { FormControl } from '@angular/forms';
import { futureDateValidator } from './date.validators';

describe('futureDateValidator', () => {
  it('accepts a date today or in the past', () => {
    const yesterday = new Date();
    yesterday.setDate(yesterday.getDate() - 1);
    const control = new FormControl(yesterday);

    expect(futureDateValidator(control)).toBeNull();
    expect(futureDateValidator(new FormControl(new Date()))).toBeNull();
  });

  it('rejects a future birth date', () => {
    const tomorrow = new Date();
    tomorrow.setDate(tomorrow.getDate() + 1);

    expect(futureDateValidator(new FormControl(tomorrow))).toEqual({ futureDate: true });
  });
});
