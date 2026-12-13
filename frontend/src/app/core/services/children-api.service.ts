import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiRecord, ChildRecord } from '../models/api.models';
import { ResourceApiService } from './resource-api.service';

@Injectable({ providedIn: 'root' })
export class ChildrenApiService extends ResourceApiService<ChildRecord> {
  constructor() {
    super('children');
  }

  linkGuardian(childId: string | number, guardianId: string | number): Observable<ApiRecord> {
    return this.post(`children/${childId}/guardians`, { guardianId });
  }

  getChild(childId: string | number): Observable<ApiRecord> {
    return this.get(`children/${childId}`);
  }

  replaceGuardian(childId: string | number, guardianId: string | number): Observable<ApiRecord> {
    return this.put(`children/${childId}/guardians`, { guardianId });
  }
}
