import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiRecord } from '../models/api.models';

@Injectable({ providedIn: 'root' })
export class ApiBaseService {
  protected readonly http = inject(HttpClient);
  private readonly baseUrl = environment.apiBaseUrl;

  protected get<T>(path: string, params?: Record<string, string | number>): Observable<T> {
    let httpParams = new HttpParams();
    for (const [key, value] of Object.entries(params ?? {})) {
      httpParams = httpParams.set(key, String(value));
    }

    return this.http.get<T>(this.url(path), { params: httpParams });
  }

  protected post<T>(path: string, body: unknown): Observable<T> {
    return this.http.post<T>(this.url(path), body);
  }

  protected put<T>(path: string, body: unknown): Observable<T> {
    return this.http.put<T>(this.url(path), body);
  }

  protected delete<T>(path: string): Observable<T> {
    return this.http.delete<T>(this.url(path));
  }

  protected collection<T extends ApiRecord>(path: string): Observable<T[]> {
    return this.get<unknown>(path).pipe(map((response) => this.asCollection<T>(response, path)));
  }

  protected asCollection<T extends ApiRecord>(response: unknown, path: string): T[] {
    if (Array.isArray(response)) {
      return response as T[];
    }
    if (typeof response === 'object' && response !== null) {
      const body = response as Record<string, unknown>;
      for (const key of ['items', 'content', 'data']) {
        if (Array.isArray(body[key])) {
          return body[key] as T[];
        }
      }
    }
    throw new Error(`A API retornou uma lista inválida para ${path}.`);
  }

  protected url(path: string): string {
    return `${this.baseUrl}/${path.replace(/^\/+/, '')}`;
  }
}
