import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiRecord, ClassGroupRecord } from '../models/api.models';
import { ResourceApiService } from './resource-api.service';

@Injectable({ providedIn: 'root' })
export class SchoolStructureApiService extends ResourceApiService<ClassGroupRecord> {
  constructor() {
    super('class-groups');
  }

  listUnits(): Observable<ApiRecord[]> {
    return this.collection<ApiRecord>('school-units');
  }

  listClassrooms(): Observable<ApiRecord[]> {
    return this.collection<ApiRecord>('classrooms');
  }

  createUnit(payload: Record<string, unknown>): Observable<ApiRecord> {
    return this.post<ApiRecord>('school-units', payload);
  }

  createClassroom(payload: Record<string, unknown>): Observable<ApiRecord> {
    return this.post<ApiRecord>('classrooms', payload);
  }
}
