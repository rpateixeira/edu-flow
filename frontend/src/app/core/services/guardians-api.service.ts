import { Injectable } from '@angular/core';
import { GuardianRecord } from '../models/api.models';
import { ResourceApiService } from './resource-api.service';

@Injectable({ providedIn: 'root' })
export class GuardiansApiService extends ResourceApiService<GuardianRecord> {
  constructor() {
    super('guardians');
  }
}
