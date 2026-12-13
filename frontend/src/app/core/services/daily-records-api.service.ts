import { Injectable } from '@angular/core';
import { ApiRecord } from '../models/api.models';
import { ResourceApiService } from './resource-api.service';

@Injectable({ providedIn: 'root' })
export class DailyRecordsApiService extends ResourceApiService<ApiRecord> {
  constructor() {
    super('daily-class-records');
  }
}
