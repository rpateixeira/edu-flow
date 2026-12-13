import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiId, ApiRecord } from '../models/api.models';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class AttendanceApiService extends ApiBaseService {
  list(): Observable<ApiRecord[]> {
    return this.collection<ApiRecord>('attendance-sessions');
  }

  open(payload: { classGroupId: string | number; attendanceDate: string }): Observable<ApiRecord> {
    return this.post<ApiRecord>('attendance-sessions', payload);
  }

  saveRecords(id: ApiId, records: ApiRecord[]): Observable<ApiRecord> {
    return this.put<ApiRecord>(`attendance-sessions/${id}/records`, records);
  }

  close(id: ApiId): Observable<void> {
    return this.post<void>(`attendance-sessions/${id}/close`, {});
  }
}
