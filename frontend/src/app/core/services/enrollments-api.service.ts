import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiId, EnrollmentRecord } from '../models/api.models';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class EnrollmentsApiService extends ApiBaseService {
  list(): Observable<EnrollmentRecord[]> {
    return this.collection<EnrollmentRecord>('enrollments');
  }

  create(payload: Record<string, unknown>): Observable<EnrollmentRecord> {
    return this.post<EnrollmentRecord>('enrollments', payload);
  }

  transfer(id: ApiId, payload: Record<string, unknown>): Observable<EnrollmentRecord> {
    return this.post<EnrollmentRecord>(`enrollments/${id}/transfer`, payload);
  }

  cancel(id: ApiId): Observable<void> {
    return this.post<void>(`enrollments/${id}/cancel`, {});
  }
}
