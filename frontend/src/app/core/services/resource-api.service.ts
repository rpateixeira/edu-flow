import { Observable, map } from 'rxjs';
import { ApiBaseService } from './api-base.service';
import { ApiRecord } from '../models/api.models';

export class ResourceApiService<T extends ApiRecord = ApiRecord> extends ApiBaseService {
  protected resourcePath: string;

  constructor(resourcePath: string) {
    super();
    this.resourcePath = resourcePath;
  }

  selectResource(resourcePath: string): void {
    this.resourcePath = resourcePath;
  }

  list(params?: Record<string, string | number>): Observable<T[]> {
    if (!params || Object.keys(params).length === 0) {
      return this.collection<T>(this.resourcePath);
    }
    return this.get<unknown>(this.resourcePath, params).pipe(
      map((response) => this.asCollection<T>(response, this.resourcePath)),
    );
  }

  create(payload: Record<string, unknown>): Observable<T> {
    return this.post<T>(this.resourcePath, payload);
  }

  update(id: string | number, payload: Record<string, unknown>): Observable<T> {
    return this.put<T>(`${this.resourcePath}/${id}`, payload);
  }
}
