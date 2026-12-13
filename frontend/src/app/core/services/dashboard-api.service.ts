import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { DashboardOverview } from '../models/api.models';
import { ApiBaseService } from './api-base.service';

@Injectable({ providedIn: 'root' })
export class DashboardApiService extends ApiBaseService {
  overview(): Observable<DashboardOverview> {
    return this.get<DashboardOverview>('dashboard/overview');
  }
}
