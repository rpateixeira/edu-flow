import { Injectable } from '@angular/core';
import { StaffRecord } from '../models/api.models';
import { ResourceApiService } from './resource-api.service';

@Injectable({ providedIn: 'root' })
export class StaffApiService extends ResourceApiService<StaffRecord> {
  constructor() {
    super('staff');
  }
}
