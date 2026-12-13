import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiRecord, ChildRecord } from '../models/api.models';
import { ApiBaseService } from './api-base.service';
import { ResourceApiService } from './resource-api.service';

@Injectable({ providedIn: 'root' })
export class ChildrenApiService extends ResourceApiService<ChildRecord> {
  constructor() {
    super('children');
  }

  linkGuardian(childId: string | number, guardianId: string | number): Observable<ApiRecord> {
    return this.post(`children/${childId}/guardians`, { guardianId });
  }
}
