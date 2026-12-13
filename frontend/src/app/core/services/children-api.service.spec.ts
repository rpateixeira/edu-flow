import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ChildrenApiService } from './children-api.service';

describe('ChildrenApiService', () => {
  let service: ChildrenApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ChildrenApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads children from the centralized API base URL', () => {
    const children = [{ id: 8, fullName: 'Criança Exemplo', birthDate: '2021-05-04' }];
    let response: unknown;

    service.list().subscribe((result) => (response = result));

    const request = http.expectOne('http://localhost:8080/api/v1/children');
    expect(request.request.method).toBe('GET');
    request.flush(children);
    expect(response).toEqual(children);
  });

  it('supports the API collection response envelope', () => {
    let response: unknown;

    service.list().subscribe((result) => (response = result));
    http.expectOne('http://localhost:8080/api/v1/children').flush({ content: [{ id: 1 }] });

    expect(response).toEqual([{ id: 1 }]);
  });
});
